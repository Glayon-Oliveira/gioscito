package com.lmlasmo.gioscito.core.flow.data;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.content.FieldContentParserMap;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.crud.content.UnknownFieldVerifier;
import com.lmlasmo.gioscito.core.system.SystemField;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class PsQueryProducer {
	
	@NonNull @Getter private String collectionName;
	@NonNull private Set<SystemField> systemFields;
	@NonNull private UnknownFieldVerifier fieldVerifier;
	@NonNull private FieldContentParserMap contentParserMap;

	protected abstract PsQuery parse(Map<String, String> params);
	
	public PsQuery produce(Map<String, String> params) {
		PsQuery psQuery = parse(params);
		
		Set<String> keys = new HashSet<>();
		
		keys.addAll(psQuery.getSort().getProperties());
		keys.add(psQuery.getCriteria().getKey());
		keys.addAll(extractKeysFromCriteria(psQuery.getCriteria()));
		
		fieldVerifier.verify(keys, true);
		
		return psQuery;
	}
	
	private Set<String> extractKeysFromCriteria(PsCriteria criteria) {
		if(criteria == null) return Set.of();
		
		Set<String> keys = new HashSet<>();
		
		keys.add(criteria.getKey());
		keys.addAll(criteria.getCriteria().keySet());
		
		criteria.getAndCriteriaChain().stream()
		.map(c -> extractKeysFromCriteria(c))
		.forEach(keys::addAll);
		
		criteria.getOrCriteriaChain().stream()
		.map(c -> extractKeysFromCriteria(c))
		.forEach(keys::addAll);
		
		return keys;
	}

    protected boolean isSpecial(String key) {
        return "limit".equals(key) || "start".equals(key) || "sort".equals(key);
    }

    protected PsQuery applySpecial(PsQuery query, String key, String value, PsCriteria root) {
        query = ensureQuery(query, root);

        switch (key) {
            case "limit":
                query.limit(Long.parseLong(value));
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
            query = PsQuery.of(root != null ? root : PsCriteria.where("dummy"));
        }
        return query;
    }

    protected void applyOperator(PsCriteria criteria, String operator, String key, String value) {
    	List<Object> values;
    	
        switch (operator) {
            case "eq":
                criteria.eq(value);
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
    	
    	FieldContentParser parser = contentParserMap.get(key);
    	
    	if(parser == null) return value;
    	
    	return parser.parse(value);
    }
    
    private Object parseSystemFieldValue(String key, Object value) {
    	SystemField systemField = systemFields.stream()
    			.filter(sf -> sf.getName().equals(key))
    			.findFirst()
    			.orElse(null);
    	
    	return (systemField == null) ? value : systemField.parse(value);
    }
	
}
