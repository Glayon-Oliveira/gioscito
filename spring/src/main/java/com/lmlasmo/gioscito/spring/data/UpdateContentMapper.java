package com.lmlasmo.gioscito.spring.data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.data.mongodb.core.aggregation.AggregationExpression;
import org.springframework.data.mongodb.core.aggregation.AggregationUpdate;
import org.springframework.data.mongodb.core.aggregation.ArithmeticOperators;
import org.springframework.data.mongodb.core.aggregation.ArrayOperators;
import org.springframework.data.mongodb.core.aggregation.ArrayOperators.ArrayOperatorFactory;
import org.springframework.data.mongodb.core.aggregation.ArrayOperators.ConcatArrays;
import org.springframework.data.mongodb.core.aggregation.ArrayOperators.Size;
import org.springframework.data.mongodb.core.aggregation.ArrayOperators.Slice;
import org.springframework.data.mongodb.core.aggregation.ComparisonOperators;
import org.springframework.data.mongodb.core.aggregation.ConditionalOperators;
import org.springframework.data.mongodb.core.aggregation.ConditionalOperators.Cond;
import org.springframework.data.mongodb.core.aggregation.LiteralOperators;
import org.springframework.data.mongodb.core.aggregation.LiteralOperators.Literal;
import org.springframework.data.mongodb.core.query.UpdateDefinition;

import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.UnsetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UpdateContentMapper {

	public static UpdateDefinition buildUpdate(UpdateContent update) {
		AggregationUpdate definition = null;
		
		SetterUpdateContent setter = update.getSetter();
		UnsetterUpdateContent unsetter = update.getUnsetter();
		
		if(!setter.isEmpty()) {
			definition = AggregationUpdate.update();
			buildSetterUpdate(definition, setter);
		}
		
		if(!unsetter.isEmpty()) {
			if(definition == null) {
				definition = AggregationUpdate.update();
			}
			
			buildUnsetterUpdate(definition, unsetter);
		}
		
		return definition;
	}
	
	private static void buildSetterUpdate(AggregationUpdate definition, SetterUpdateContent update) {
		Map<String, Object> pathUpdate = update.pathValueMap();
		
		List<String> keys = pathUpdate.keySet()
    			.stream()
    			.sorted(Comparator.comparingInt(value -> value.split("\\.").length)).toList();
		
		for(String key: keys) {
			Object value = pathUpdate.get(key);
			
			String cleanedKey = key.replaceAll("\\[.*?\\]", "");
			
			AggregationExpression expression = buildSetterExpression(key, value);
			
			definition.set(cleanedKey).toValue(expression);
		}
	}
	
	private static AggregationExpression buildSetterExpression(String path, Object value) {
		Pattern pattern = Pattern.compile("^.*\\w+\\[(\\d+|\\+)\\]$");
		Matcher matcher = pattern.matcher(path);
		
		if(matcher.find()) {
			String index = matcher.group(1);
			
			if(index.equals("+")) {
				return buildAppendExpression(path, value);
			}else {
				return buildIndexExpression(Integer.parseInt(index), path, value);
			}
		}
		
		return LiteralOperators.valueOf(value).asLiteral();
	}
	
	private static AggregationExpression buildAppendExpression(String path, Object value) {
		String cleanedSubpath = path.replaceAll("\\[.*?\\]", "");
		
		List<Object> values = new ArrayList<>();
		values.add(value);
		
		return ArrayOperators.arrayOf(cleanedSubpath)
				.concat(LiteralOperators.valueOf(values).asLiteral());
	}
	
	private static AggregationExpression buildIndexExpression(int index, String path, Object value) {
		String cleanedPath = path.replaceAll("\\[.*?\\]", "");
		
		List<Object> values = new ArrayList<>();
		values.add(value);
		
		Literal newIndexedItem = LiteralOperators.valueOf(values).asLiteral();
		
		ArrayOperatorFactory arrayFac = ArrayOperators.arrayOf(cleanedPath);
		
		Size size = arrayFac.length();
		Slice slice = arrayFac.slice();
		
		Slice left = slice.itemCount(index);
		
		Cond right = Cond.when(
				ComparisonOperators.valueOf(size)
				.greaterThanValue(index+1)
				)
				.thenValueOf(
					slice.offset(index+1)
					.itemCount(ArithmeticOperators.valueOf(size).subtract(index+1))
				)
				.otherwise(Collections.emptyList());
		
		return ConcatArrays.arrayOf(left)
				.concat(newIndexedItem)
				.concat(right);
	}
	
	private static void buildUnsetterUpdate(AggregationUpdate definition, UnsetterUpdateContent update) {
		Map<String, Boolean> pathUpdate = update.pathValueMap();
        
    	List<String> keys = pathUpdate.keySet()
    			.stream()
    			.sorted(Comparator.comparingInt(value -> value.split("\\.").length)).toList();
    	
    	Pattern pattern = Pattern.compile("\\.?(.*)\\[(\\d+)\\]");
    	
    	for(String key: keys) {
    		boolean value = pathUpdate.get(key);
    		
    		if(value) {
    			Matcher matcher = pattern.matcher(key);
    			
    			if(matcher.find()) {
    				String field = matcher.group(1).replaceAll("\\[.*?\\]", "");
    				int index = Integer.parseInt(matcher.group(2));
    				
    				ArrayOperatorFactory array = ArrayOperators.arrayOf(field);
    				Size size = array.length();
    				Slice slice = array.slice();
    				
    				Slice left = slice.itemCount(index);
    				
    				Cond right = ConditionalOperators.when(
    						ComparisonOperators.valueOf(size)
    						.greaterThanValue(index+1)
    						)
    						.then(slice.offset(index+1).itemCount(size))
    						.otherwise(Collections.emptyList());
    				
    				definition.set(field).toValue(ArrayOperators.ConcatArrays.arrayOf(left).concat(right));
    			}else {
    				definition.unset(key.replaceAll("\\[.*?\\]", ""));
    			}
    		}
    	}
	}
	
}
