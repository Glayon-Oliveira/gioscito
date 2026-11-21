package com.lmlasmo.gioscito.core.schema.compiler;

import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.fail;
import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.ok;

import java.util.Map;

import com.lmlasmo.gioscito.core.schema.PipeOutput;

public class PipeOutputResolver {

	@SuppressWarnings("unchecked")
	public PipeComponentResult<PipeOutput> resolve(Object value) {
		if(value == null) {
			return ok(new PipeOutput(null, null));
		}else if(!(value instanceof Map<?,?>)) {
			return fail(
					"Output",
					"When present must be a value map."
					);
		}
		
		Map<String, ?> output = (Map<String, ?>) value;
		
		Integer maxLimit = null;
		Integer defaultLimit = null;
		
		if(output.containsKey("limit")) {
			if(output.get("limit") instanceof Map<?,?> map) {
				Map<String, Object> limitMap = (Map<String, Object>) map;
				
				try {
					maxLimit = limitMap.containsKey("max")
							? Integer.parseInt(limitMap.get("max").toString())
							: null;
					
					defaultLimit = limitMap.containsKey("default")
							? Integer.parseInt(limitMap.get("default").toString())
							: null;
				}catch(Exception e) {
					return fail(new PipeComponentError(
							"Output limit",
							"The 'max' and 'default' must be a 64 bits integer"
							));
				}
			}else {
				return fail(new PipeComponentError(
						"Output limit",
						"Must be a values map"
						));
			}
		}
		
		return ok(new PipeOutput(maxLimit, defaultLimit));
	}
	
}
