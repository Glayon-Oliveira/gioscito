package com.lmlasmo.gioscito.core.schema.compiler;

import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.fail;
import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.ok;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.schema.PipeInput;
import com.lmlasmo.gioscito.core.schema.PipeOutput;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PipeAssembler {
	
	@NonNull PipeInputResolver inputResolver;
	@NonNull PipeOutputResolver outputResolver;
	@NonNull PipeStepsResolver pipeStepsResolver;
	
	public PipeAssembler(@NonNull GioscitoContext context) {
		this(
			new PipeInputResolver(),
			new PipeOutputResolver(),
			new PipeStepsResolver(context)
		);
	}
	
	@SuppressWarnings("unchecked")
	public PipeComponentResult<PipeSchema> assemble(String name, Map<String, Object> schema) {
		PipeComponentResult<PipeSchema> result = fail(Set.of());
		
		PipeComponentResult<List<String>> command = resolveCommand(schema.get("command"));
		Object method = schema.get("method");
		PipeComponentResult<PipeInput> inputResults = inputResolver.resolve(schema.get("input"));
		PipeComponentResult<PipeOutput> outputResults = outputResolver.resolve(schema.get("output"));
		PipeComponentResult<List<PipeStep>> stepsResults = null;
		
		Object steps = schema.get("steps");
		
		if(method == null) {
			result = fail(new PipeComponentError(
					"Pipe",
					"The 'method' cannot be null."
					));
		}
		
		if(steps instanceof Collection<?> ar) {
			stepsResults = pipeStepsResolver.resolve((Collection<Object>) ar);
		}else if(schema.containsKey("steps")) {
			if(result != null) {
				result = result.merge(fail(new PipeComponentError(
						"Steps",
						"The value must be a collection and cannot be null."
						)));
			}else {
				result = fail(new PipeComponentError(
						"Steps",
						"The value must be a collection and cannot be null."
						));
			}
		}else {
			stepsResults = ok(List.of());
		}
		
		if(method != null) {
			if(!Set.of("GET", "POST", "DELETE", "PUT", "PATCH").contains(method.toString().toUpperCase())) {
				result = result.merge(fail(
						new PipeComponentError(
								"Method",
								"Must be a http method"
								)
						));
			}
		}
		
		if(result.isFailure() || inputResults.isFailure() || outputResults.isFailure()
				|| stepsResults.isFailure() || command.isFailure()) {
			
			Set<PipeComponentError> errors = new LinkedHashSet<>();
			errors.addAll(result.getErrors());
			errors.addAll(inputResults.getErrors());
			errors.addAll(outputResults.getErrors());
			errors.addAll(stepsResults.getErrors());
			errors.addAll(command.getErrors());
			
			return fail(errors);
		}
		
		PipeInput input = inputResults.getValue();
		
		return ok(new PipeSchema(
			name,
			command.getValue(),
			method.toString(),
			input,
			outputResults.getValue(),
			stepsResults.getValue()
			));
	}
	
	private PipeComponentResult<List<String>> resolveCommand(Object value) {
		String segmentRegex = "^[A-Za-z0-9._~!$&'()*+,;=:@%][A-Za-z0-9._~!$&'()*+,;=:@%-]*$";
		String placeholderRegex = "^\\$\\{[A-Za-z][A-Za-z0-9_]*\\}$";
		
		PipeComponentResult<List<String>> result = fail(Set.of());
		
		List<String> items = new ArrayList<>();
		
		if(value instanceof Collection<?> command) {
			for(Object item: command) {
				if(item == null) {
					result = result.merge(fail(
							"Command",
							"The item must be not null."
							));
					
					continue;
				}else if(!(item instanceof String)) {
					result = result.merge(fail(
							"Command",
							"The item must be string."
							));
					
					continue;
				}
				
				String str = item.toString();
				
				if(str.matches(placeholderRegex)) {
					items.add(str.substring(1));
				}else if(str.contains("{") || str.contains("}")) {
					result = result.merge(fail(
							"Command",
							"Segment '%s': The variable segment must contain only letters, numbers, and underscores. Ex: ${name}."
							.formatted(str)
							));
				}else if(str.matches(segmentRegex)) {
					items.add(str);
				}else {
					result = result.merge(fail(
							"Command",
							"Segment '%s': The segment must contain letters, numbers, and URL-safe characters, not starting with `-`. Ex: {tasks}."
							.formatted(str)
							));
				}
			}
		}else {
			return fail(new PipeComponentError(
					"Pipe",
					"The 'command' must be a string array and cannot be null."
					));
		}
		
		return result.merge(ok(List.copyOf(items)));
	}
	
}
