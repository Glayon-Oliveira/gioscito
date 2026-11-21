package com.lmlasmo.gioscito.core.schema.compiler;

import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.fail;
import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.ok;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PipeStepsResolver {
	
	@NonNull private StepTemplateRegistry registry;
	
	public PipeStepsResolver(@NonNull GioscitoContext context) {
		this(context.getStepTemplateRegistry());
	}

	@SuppressWarnings("unchecked")
	public PipeComponentResult<List<PipeStep>> resolve(Object value) {
		if(value == null) {
			return ok(List.of());
		}else if(!(value instanceof Collection<?>)) {
			return fail(
					"Steps",
					"Must be a array."
					);
		}
		
		Collection<Object> values = (Collection<Object>) value;
		
		List<PipeStep> steps = new ArrayList<>();
		PipeComponentResult<List<PipeStep>> result = ok(steps);
		
		for(Object item: values) {
			if(item instanceof Map<?,?> map) {
				Entry<String, Object> ey = (Entry<String, Object>) map.entrySet()
						.stream()
						.findFirst()
						.orElse(null);
				
				if(ey == null) {
					continue;
				}
				
				PipeComponentResult<PipeStep> singlerResult = resolve(ey.getKey(), ey.getValue());
				
				if(singlerResult.isSuccessful()) {
					steps.add(singlerResult.getValue());
					continue;
				}
				
				result = result.merge(fail(singlerResult.getErrors()));
			}else {
				result = result.merge(fail(new PipeComponentError(
						"Steps",
						"The route item must be a value map with just one key."
						)));
			}
		}
		
		return result;
	}
	
	@SuppressWarnings("unchecked")
	private PipeComponentResult<PipeStep> resolve(String name, Object value) {
		if(value instanceof Map<?,?> map) {
			String use = map.remove("use").toString();
			
		    StepTemplate template = registry.getTemplates()
		    		.stream()
		    		.filter(t -> t.getName().equals(use))
		    		.findFirst()
		    		.orElse(null);
		    
		    if(template == null) {
		    	return fail(new PipeComponentError(
						"Step",
						"The template '%s' not found.".formatted(use)
						));
		    }
		    
		    PipeComponentResult<PipeStepInput> inputResult = ok(null);
		    
		    if(!template.handlesInput()) {
		    	inputResult = new PipeStepInputResolver().resolve(map.remove("input")); 
		    }
		    
		    if(inputResult.isFailure()) {
		    	return fail(inputResult.getErrors());
		    }
		    
		    return template.create(name, inputResult.getValue(), (Map<String, Object>) map);
		}else {
			return fail(new PipeComponentError(
					"Step",
					"The step must be a values map"
					));
		}
	}
	
}
