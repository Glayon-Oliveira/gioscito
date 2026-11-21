package com.lmlasmo.gioscito.schema.resource.support;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.data.CRUDOperationType;
import com.lmlasmo.gioscito.core.schema.ResourceProperty;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourcePropertyParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourcePropertyParserResult;
import com.lmlasmo.gioscito.schema.resource.CRUDResourceProperty;
import com.lmlasmo.gioscito.schema.resource.CRUDResourceProperty.Pair;

public class CRUDResourceParser implements ResourcePropertyParser {
	
	@Override
	public boolean matcher(String key) {
		return key.equals("CRUD");
	}

	@SuppressWarnings("unchecked")
	@Override
	public ResourcePropertyParserResult<? extends ResourceProperty> parse(Object value) {
		if(value == null) {
			return fail("CRUD resource", "Cannot be null."); 
		}else if(!(value instanceof Map<?,?>)) {
			return fail("CRUD resource", "Must be a value map.");
		}
		
		Map<String, Object> map = (Map<String, Object>) value;
		
		Map<CRUDOperationType, Set<Pair>> pairs = new HashMap<>();
		
		for(CRUDOperationType operator: CRUDOperationType.values()) {
			ResourcePropertyParserResult<? extends ResourceProperty> result = process(operator, map, pairs);
			
			if(result != null) {
				return result;
			}
		}
		
		for(Entry<CRUDOperationType, Set<Pair>> ey: pairs.entrySet()) {
			Set<String> pipeNames = ey.getValue()
					.stream()
					.map(p -> p.getPipeName())
					.collect(Collectors.toSet());
			
			boolean hasConflit = pairs.entrySet()
					.stream()
					.filter(y -> !y.getKey().equals(ey.getKey()))
					.flatMap(y -> y.getValue().stream())
					.anyMatch(p -> pipeNames.contains(p.getPipeName()));
			
			if(hasConflit) {
				return fail(
						"CRUD resource",
						"Found more than one defined same pipe name."
						);
			}
		}
		
		return new ResourcePropertyParserResult<>(new CRUDResourceProperty(Collections.unmodifiableMap(pairs)));
	}
	
	private ResourcePropertyParserResult<? extends ResourceProperty> process(CRUDOperationType operator, Map<String, Object> source,
			Map<CRUDOperationType, Set<Pair>> pairs) {

		Set<Pair> pairSet = pairs.get(operator);
		
		if(pairSet == null) {
			pairSet = new LinkedHashSet<>();
			pairs.put(operator, Collections.unmodifiableSet(pairSet));
		}
		
		String operatorName = operator.name();
		Set<String> names = new HashSet<>();
		
		if(source.containsKey(operatorName.toLowerCase())) {
			Object value = source.get(operatorName.toLowerCase());
			
			if(value == null) {
				return fail("CRUD resource - %s", "Must be not null.".formatted(operatorName));
			}
			
			if(value instanceof Map<?,?> createMap) {
				for(Entry<?, ?> ey: createMap.entrySet()) {
					if(ey.getValue() == null) {
						return fail(
								"CRUD resource - %s", "The value of the '%s' Must be not null."
								.formatted(operatorName, ey.getKey().toString())
								);
					}else if(!(ey.getValue() instanceof String)) {
						return fail(
								"CRUD resource - %s", "The value of the '%s' must be a string and the name of a collection."
								.formatted(operatorName, ey.getKey().toString())
								);
					}
					
					if(names.contains(ey.getKey().toString())) {
						return fail(
								"CRUD resource - %s", "Pipe name '%s' already in use."
								.formatted(operatorName, ey.getKey().toString())
								);
					}
					
					names.add(ey.getKey().toString());
					pairSet.add(new Pair(ey.getKey().toString(), ey.getValue().toString()));
				}
			}else {
				return fail("CRUD resource - %s", "Must be a value map.".formatted(operatorName));
			}
		}
		
		return null;
	}
	
	private ResourcePropertyParserResult<? extends ResourceProperty> fail(String name, String message) {
		return new ResourcePropertyParserResult<>(new ComponentParserError(name, message));
	}

}
