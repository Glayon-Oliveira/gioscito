package com.lmlasmo.gioscito.core.schema.compiler;

import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.fail;
import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.ok;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.DataType;
import com.lmlasmo.gioscito.core.schema.PipeInput.BodyType;
import com.lmlasmo.gioscito.core.schema.PipeStepInput.InputType;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;

public class PipeStepInputResolver {

	@SuppressWarnings("unchecked")
	public PipeComponentResult<PipeStepInput> resolve(Object value) {
		if(value == null) {
			return ok(new PipeStepInput());
		}else if(!(value instanceof Map<?,?>)) {
			return fail(
					"Step input",
					"Must be a value map."
					);
		}
		
		Map<String, Object> input = (Map<String, Object>) value;
		PipeComponentResult<PipeStepInput> result = fail(Set.of());
		
		DataType type = null;
		String dataReference = null;
		Map<String, String> bindings = new HashMap<>();
		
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
		
		if(!input.containsKey("binding")) {
			bindings = new HashMap<>();
		}else if(input.get("binding") instanceof Map<?,?> map) {
			bindings.putAll((Map<String, String>) map);
		}else {
			result = result.merge(fail(
					"Input",
					"The 'binding' must a map of values"
					));
		}
		
		BodyType bodyType = null;
		InputType inputType = InputType.UNI;
		
		try {
			if(input.containsKey("body")) {
				bodyType = BodyType.valueOf(input.get("body").toString().toUpperCase());
			}
		}catch(Exception e) {
			result = result.merge(fail(
					"input",
					"The 'body' accept only 'NORMAL' and 'UPDATE' values"
					));
		}
		
		try {
			if(input.containsKey("type")) {
				inputType = InputType.valueOf(input.get("type").toString().toUpperCase());
			}
		}catch(Exception e) {
			result = result.merge(fail(
					"input",
					"The 'type' accept only 'UNI', 'STREAM' and 'EITHER' values."
					));
		}
		
		if(result.isFailure()) {
			return result;
		}
		
		return ok(new PipeStepInput(inputType, dataReference, type, bodyType, bindings));
	}
	
}
