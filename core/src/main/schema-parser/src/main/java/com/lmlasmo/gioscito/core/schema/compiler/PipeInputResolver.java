package com.lmlasmo.gioscito.core.schema.compiler;

import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.fail;
import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.ok;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.schema.DataType;
import com.lmlasmo.gioscito.core.schema.PipeInput;
import com.lmlasmo.gioscito.core.schema.PipeInput.Body;
import com.lmlasmo.gioscito.core.schema.PipeInput.BodyType;
import com.lmlasmo.gioscito.core.schema.PipeInput.Param;
import com.lmlasmo.gioscito.core.schema.PipeInput.Query;

public class PipeInputResolver {
	
	@SuppressWarnings("unchecked")
	public PipeComponentResult<PipeInput> resolve(Object value) {
		if(value == null) {
			return ok(new PipeInput());
		}else if(!(value instanceof Map<?,?>)) {
			return fail(
					"Input",
					"Must be a value map."
					);
		}
		
		Map<String,?> input = (Map<String, ?>) value;
		
		PipeComponentResult<PipeInput> result = fail(Set.of());
		
		DataType type = null;
		String dataReference = null;
		
		if(input.containsKey("collection")) {
			type = DataType.COLLECTION_REFERENCE;
			
			if(input.get("collection") != null) {
				dataReference = input.get("collection").toString();
			}
		}else if(input.containsKey("struct")) {
			type = DataType.STRUCT_REFERENCE;
			
			if(input.get("struct") != null) {
				dataReference = input.get("struct").toString();
			}
		}
		
		if(type == null) {
			result = fail(new PipeComponentError(
					"Input",
					"The 'collection' or 'struct' key not found"
					));
		}else if(dataReference == null) {
			result = fail(new PipeComponentError(
					"Input",
					"The '%s' must be a string"
					.formatted(type == DataType.COLLECTION_REFERENCE ? "collection" : "struct")
					));
		}
		
		PipeComponentResult<Set<Param>> paramResult = resolveParams(input.get("param"));
		PipeComponentResult<Set<String>> headerResult = resolveHeader(input.get("header"));
		PipeComponentResult<Query> queryResult = input.containsKey("query")
				? resolveQuery(input.get("query"))
				: ok(null);
		
		PipeComponentResult<Body> bodyResult = resolveBody(input.get("body"));
		
		if(result.isFailure() || paramResult.isFailure() || headerResult.isFailure() || queryResult.isFailure() || bodyResult.isFailure()) {
			return result.merge(fail(paramResult.getErrors()))
					.merge(fail(headerResult.getErrors()))
					.merge(fail(queryResult.getErrors()))
					.merge(fail(bodyResult.getErrors()));
		}
		
		return ok(new PipeInput(
				dataReference,
				type,
				queryResult.getValue(),
				bodyResult.getValue(),
				paramResult.getValue(),
				headerResult.getValue()
				));
	}
	
	private PipeComponentResult<Body> resolveBody(Object value) {
		if(value == null) {
			return ok(null);
		}
		
		if(value instanceof String str) {
			try {
				BodyType type = BodyType.valueOf(str.toUpperCase());
				
				return ok(new Body(type));
			}catch(Exception e) {
				return fail(
						"Body",
						"Must be 'normal' or 'update' values."
						);
			}
		}else if(value instanceof Map<?,?> map) {
			PipeComponentResult<Body> result = ok(null);
			BodyType type = null;
			Set<String> ignoredFields = new HashSet<>();
			
			if(map.containsKey("type")) {
				try {
					type = BodyType.valueOf(map.get("type").toString().toUpperCase());
				}catch(Exception e) {
					result = result.merge(fail(
							"Body",
							"Must be 'normal' or 'update' values."
							));
				}
			}
			
			if(map.containsKey("ignore_fields")) {
				if(map.get("ignore_fields") instanceof Collection<?> items) {
					for(Object item: items) {
						if(item instanceof String str) {
							ignoredFields.add(str);
						}else {
							result = result.merge(fail(
									"Body - 'ignore_fields'",
									"'ignore_fields' have must only string values"
									));
						}
					}
				}else {
					result = result.merge(fail(
							"Body",
							"Must be a array"
							));
				}
			}
			
			if(result.isFailure()) {
				return result;
			}
			
			return ok(new Body(type, Collections.unmodifiableSet(ignoredFields)));
		}else {
			return fail(
					"Body",
					"Must be a string or values map."
					);
		}
	}
	
	private PipeComponentResult<Set<Param>> resolveParams(Object value) {
		if(value == null) {
			return ok(Set.of());
		}
		
		if(value instanceof Map<?, ?> map) {
			Set<Param> params = new HashSet<>();
			Set<Param> view = Collections.unmodifiableSet(params);
			
			PipeComponentResult<Set<Param>> result = ok(view);
			
			for(Entry<?, ?> ey: map.entrySet()) {
				String name = ey.getKey().toString();
				String field = null;
				boolean required = false;
				
				if(ey.getValue() instanceof String str) {
					field = str;
				}else if(ey.getValue() instanceof Map<?, ?> vMap) {
					if(vMap.get("field") instanceof String str) {
						field = str;
					}else {
						result = result.merge(fail(
								"Params",
								"%s: The 'field' must be a string"
								.formatted(name)
								));
					}
					
					if(vMap.get("required") instanceof Boolean bool) {
						required = bool;
					}else if(vMap.containsKey("required")) {
						result = result.merge(fail(
								"Param",
								"%s: The 'required' must be a boolean"
								.formatted(name)
								));
					}
				}else {
					result = result.merge(fail(
							"Param",
							"%s: The value must be a string or a value map with 'field' and optional 'required' keys"
							.formatted(name)
							));
				}
				
				if(result.isSuccessful()) {
					params.add(new Param(name, field, required));
				}
			}
			
			return result;
		}else {
			return fail(new PipeComponentError(
					"Param",
					"Must be a values map"
					));
		}
	}
	
	private PipeComponentResult<Set<String>> resolveHeader(Object value) {
		if(value == null) {
			return ok(Set.of());
		}
		
		if(value instanceof Collection<?> items) {
			boolean match = items.stream()
					.allMatch(i -> i instanceof String);
			
			if(!match) {
				return fail(
						"Headers",
						"The items must be only string."
						);
			}
			
			Set<String> headers = items.stream()
					.map(i -> i.toString().toUpperCase())
					.collect(Collectors.toSet());
			
			return ok(headers);
		}else {
			return fail(new PipeComponentError(
					"Header",
					"Must be a array of required headers."
					));
		}
	}
	
	private PipeComponentResult<Query> resolveQuery(Object value) {
		if(value == null) {
			return fail(
					"query",
					"Must be a boolean or a field list");
		}
		
		if(value instanceof Boolean bool) {
			if(bool) {
				return ok(new Query(Set.of(), false));
			}
			
			return ok(null);
		}else if(value instanceof Collection<?> items) {
			if(items.isEmpty()) {
				return ok(new Query(Set.of(), false));
			}
			
			Set<String> fields = new HashSet<>();
			Set<String> view = Collections.unmodifiableSet(fields);
			
			boolean allow = items.stream()
					.anyMatch(i -> i instanceof String);
			boolean ignore = items.stream()
					.anyMatch(i -> i instanceof Map);
			
			if(allow && ignore) {
				return fail(
						"query",
						"The list have must only a item kind. Cannot merge allowed fields && ignored fields."
						);
			}else if(!allow && !ignore) {
				return fail(
						"query",
						"The items must be a string or a map with 'ignore' as value."
						);
			}
			
			PipeComponentResult<Query> result = ok(null);
			
			for(Object item: items) {
				if(item instanceof String str) {
					fields.add(str);
				}else if(item instanceof Map<?,?> map) {
					Entry<?, ?> ey = map.entrySet().iterator().next();
					
					String field = ey.getKey().toString();
					
					if(ey.getValue() instanceof String str && str.equals("ignore")) {
						fields.add(field);
					}else {
						result = result.merge(fail(
								"query",
								"'%s': Must be 'ignore'"
								));
					}
				}
			}
			
			if(result.isFailure()) {
				return result;
			}
			
			return ok(new Query(view, allow));
		}else {
			return fail(new PipeComponentError(
					"Header",
					"Must be a values map"
					));
		}
	}
	
}
