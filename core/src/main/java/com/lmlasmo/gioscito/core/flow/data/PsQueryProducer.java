package com.lmlasmo.gioscito.core.flow.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.flow.content.ContentParserException;
import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.FieldContentParserMap;
import com.lmlasmo.gioscito.core.flow.content.ParserResult;
import com.lmlasmo.gioscito.core.flow.content.UnknownFieldVerifier;
import com.lmlasmo.gioscito.core.schema.SystemField;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@AllArgsConstructor
public class PsQueryProducer {
	
	private static final Pattern FILTER_PATTERN = Pattern.compile("^(?:(and|or)\\.)?(.+)\\.([^.]+)$");
	
	@NonNull @Getter private String collectionName;
	@NonNull private Set<SystemField> systemFields;
	@NonNull private UnknownFieldVerifier fieldVerifier;
	@NonNull private FieldContentParserMap contentParserMap;
	private Integer maxLimit;
	private Integer defaultLimit;
	
	public PsQuery produce(Map<String, String> params) {
		PsQuery psQuery = parse(params);
		
		PsQueryUnknownFieldVerifier.verify(psQuery, fieldVerifier);
		
		return psQuery;
	}	

	protected PsQuery parse(Map<String, String> params) {
	    PsCriteria root = null;
	    PsQuery query = null;

	    for (Map.Entry<String, String> entry : params.entrySet()) {

	        String key = entry.getKey();
	        String value = entry.getValue();

	        if (isSpecial(key)) {
	            query = applySpecial(query, key, value, root);
	            continue;
	        }

	        Matcher matcher = FILTER_PATTERN.matcher(key);

	        if (!matcher.matches()) {
	            continue;
	        }

	        String logical = matcher.group(1);
	        String field = matcher.group(2);
	        String operator = matcher.group(3);

	        PsCriteria criteria = PsCriteria.where(field);

	        applyOperator(criteria, operator, field, value);

	        if (root == null) {
	            root = criteria;
	            continue;
	        }

	        if ("or".equalsIgnoreCase(logical)) {
	            root.or(criteria);
	        } else {
	            root.and(criteria);
	        }
	    }

	    return ensureQuery(query, root);
	}

    protected boolean isSpecial(String key) {
        return "limit".equals(key) || "start".equals(key) || "sort".equals(key);
    }

    protected PsQuery applySpecial(PsQuery query, String key, String value, PsCriteria root) {
        query = ensureQuery(query, root);

        switch (key) {
            case "limit":
            	if(value == null && defaultLimit != null) {
            		query.limit(defaultLimit);
            	}else if(value != null) {
            		long limit = Long.parseLong(value);
            		
            		if(maxLimit != null && limit > maxLimit) {
            			query.limit(maxLimit);
            		}else {
            			query.limit(limit);
            		}
            	}
                break;
            case "start":
                query.start(Long.parseLong(value));
                break;
            case "sort":
                query.sort(parseSort(value));
                break;
        }

        return query;
    }

    protected PsQuery ensureQuery(PsQuery query, PsCriteria root) {
    	if (query == null) {
            query = (root != null) ? PsQuery.of(root) : (new PsQuery());
        }
        
        return query;
    }

    protected void applyOperator(PsCriteria criteria, String operator, String key, String value) {
    	List<Object> values;
    	
        switch (operator) {
            case "eq":
                criteria.eq(parseValue(key, value));
                break;
            case "gt":
                criteria.gt(parseValue(key, value));
                break;
            case "gte":
                criteria.gte(parseValue(key, value));
                break;
            case "lt":
                criteria.lt(parseValue(key, value));
                break;
            case "lte":
                criteria.lte(parseValue(key, value));
                break;
            case "in":
            	if(value == null) break;
            	values = Stream.of(value.split(","))
            			.map(v -> parseValue(key, v))
            			.toList();
            	
                criteria.in(values);
                break;
            case "nin":
            	values = Stream.of(value.split(","))
            			.map(v -> parseValue(key, v))
            			.toList();
            	
            	criteria.nin(values);
                break;
            case "exists":
                criteria.exists(Boolean.parseBoolean(value));
                break;
            case "regex":
                criteria.regex(value);
                break;
            default:
                throw new IllegalArgumentException("Invalid operator: " + operator);
        }
    }

    protected PsSort parseSort(String value) {

        String[] fields = value.split(",");
        List<String> props = new ArrayList<>();

        PsSort sort = null;

        for (String f : fields) {
            if (f.startsWith("-")) {
                props.add(f.substring(1));
                sort = PsSort.by(props.toArray(new String[0])).desc();
            } else {
                props.add(f);
                sort = PsSort.by(props.toArray(new String[0])).asc();
            }
        }

        return sort;
    }
    
    private Object parseValue(String key, Object value) {
    	if(fieldVerifier.getSystemFieldKeys().contains(key)) {
    		return parseSystemFieldValue(key, value);
    	}
    	
    	String[] parts = key.split("\\.");
    	
    	Map<String, Object> content = buildContent(key.split("\\."), value);
    	
    	FieldContentParser parser = contentParserMap.get(content.get(parts[0]));
    	
    	if(parser == null) return value;
    	
    	ParserResult result = parser.parse(value);
    	
    	if(result.isSucessful()) {
    		return result.getValue();
    	}else {
    		throw new ContentParserException(Map.of(key, result.getErrors()));
    	}
    }
    
    private Map<String, Object> buildContent(String[] keyParts, Object value) {
    	Map<String, Object> content = new HashMap<>();
    	
    	if(keyParts.length == 1) {
    		content.put(keyParts[0], value);
    	}else {
    		for(int cc = 0; cc < keyParts.length; cc++) {
        		if(cc == keyParts.length-1) {
        			content.put(keyParts[cc], value);
        		}else {
        			content.put(
        				String.join(".", Arrays.copyOfRange(keyParts, cc+1, keyParts.length)),
        				value
        				);
        		}
        	}
    	}
    	
    	return content;
    }
    
    private Object parseSystemFieldValue(String key, Object value) {
    	SystemField systemField = systemFields.stream()
    			.filter(sf -> sf.getName().equals(key))
    			.findFirst()
    			.orElse(null);
    	
    	return (systemField == null) ? value : systemField.parse(value);
    }
	
}
