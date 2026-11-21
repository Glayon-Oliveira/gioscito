package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import static com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult.fail;
import static com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult.ok;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.DataType;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.PipeInput;
import com.lmlasmo.gioscito.core.schema.PipeInput.Param;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;
import com.lmlasmo.gioscito.core.schema.PipeStepInput.InputType;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput.OutputBody;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput.OutputType;
import com.lmlasmo.gioscito.core.schema.StructSchema;
import com.lmlasmo.gioscito.core.schema.StructType;

class PipeSchemaBaseValidator implements ComponentValidator {

	@Override
	public ComponentValidationResult validate(FullSchema schema) {
		ComponentValidationResult result = verifyNames(schema);
		
		if(result.isFailure()) {
			return result;
		}
		
		return schema.getPipes()
				.stream()
				.map(p -> validate(schema, p))
				.reduce(result, ComponentValidationResult::merge);
	}
	
	public ComponentValidationResult validate(FullSchema schema, PipeSchema pipe) {
		ComponentValidationResult result = verifyPath(schema, pipe);
		
		if(pipe.getInput().isDefined()) {
			String dataReference = pipe.getInput().getDataReference();
			DataType type = pipe.getInput().getType();
			
			result = result.merge(verifyDataReference(schema, dataReference, type));
		}
		
		if(result.isFailure()) {
			return result;
		}
		
		result = result
				.merge(verifyParams(schema, pipe.getName(), pipe.getInput()))
				.merge(verifySteps(schema, pipe));
		
		return result;
	}
	
	private ComponentValidationResult verifyNames(FullSchema schema) {
		Set<String> names = new HashSet<>();
		Set<String> extra = new HashSet<>();
		
		for(PipeSchema pipe: schema.getPipes()) {
			String name = pipe.getName();
			
			if(names.contains(name)) {
				extra.add(name);
			}else {
				names.add(name);
			}
		}
		
		if(!extra.isEmpty()) {
			return fail(
					"Pipe",
					"Found more than one reference to: " + String.join(", ", extra)
					);
		}
		
		return ok();
	}
	
	private ComponentValidationResult verifyParams(FullSchema schema, String pipeName, PipeInput input) {
		ComponentValidationResult result = ok();
		
		if(!input.isDefined()) {
			return result;
		}
		
		Set<Param> params = input.getParams();
		
		String dataReference = input.getDataReference();
		DataType type = input.getType();
		
		StructSchema struct = type == DataType.COLLECTION_REFERENCE
				? find(dataReference, schema.getCollections())
				: find(dataReference, schema.getStructs());
		
		for(Param param: params) {
			if(find(param.getField(), struct.getFields()) == null) {
				result = result.merge(fail(
						"Pipe '%s' - Param".formatted(param.getField()),
						"'%s': The field '%s' not found"
						.formatted(param.getField())
						));
			}
		}
		
		return result;
	}
	
	private ComponentValidationResult verifySteps(FullSchema schema, PipeSchema pipe) {
		ComponentValidationResult result = ok();
		
		if(!pipe.getSteps().isEmpty()) {
			PipeStep firstStep = pipe.getSteps().get(0);
			
			if(firstStep.getInput().dataReferenceIsDefined()) {
				result = result.merge(verifyInput(schema, pipe.getName(), pipe.getInput(), firstStep));
			}
			
			List<PipeStep> route = pipe.getSteps();
			
			PipeStepOutput lastWithBody = null;
			OutputType lastOutputType = null;
			
			for(int cc = 0; cc < route.size()-1; cc++) {
				PipeStep current = route.get(cc);
				PipeStep next = route.get(cc+1);
				
				PipeStepOutput output = current.getOutput();
				OutputBody outputBody = output.getOutputBody();
				
				if(output.getType() != OutputType.SAME) {
					lastOutputType = output.getType();
				}
				
				if(outputBody != null) {
					lastWithBody = current.getOutput();
				}
				
				result = result.merge(verifyInput(schema, pipe.getName(), pipe.getInput(), lastWithBody, current, next));
				result = result.merge(verifyOutputType(pipe.getName(), next.getName(), lastOutputType, current.getOutput(), next.getInput()));
			}
		}
		
		return result;
	}
	
	private ComponentValidationResult verifyPath(FullSchema schema, PipeSchema pipe) {
		PipeInput input = pipe.getInput();
	    List<String> command = pipe.getCommand();

	    String placeholderRegex = "\\{([^{}]+)\\}";

	    boolean hasVariables = command.stream()
	            .anyMatch(c -> c.matches(placeholderRegex));

	    if(hasVariables && !input.isDefined()) {
	        return fail(
	                "Pipe '%s'".formatted(pipe.getName()),
	                "The command contains variables, but the data reference is not defined."
	        );
	    }
	    
	    DataType type = input.isDefined() ? input.getType() : null;

	    StructSchema struct = input.isDefined()
	            ? type == DataType.COLLECTION_REFERENCE
	                    ? find(input.getDataReference(), schema.getCollections())
	                    : find(input.getDataReference(), schema.getStructs())
	            : null;

	    ComponentValidationResult result = ComponentValidationResult.ok();
		
	    for(String segment: command) {
	    	if(!segment.matches(placeholderRegex)) {
	    		continue;
	    	}
	    	
	    	String binding = segment.replace("{", "").replace("}", "");
	    	
	    	if(type == DataType.COLLECTION_REFERENCE && binding.equals("id")) {
	            continue;
	        }
	    	
	    	if(find(binding, struct.getFields()) == null) {
	            result = result.merge(ComponentValidationResult.fail(
	                    new ComponentValidationError(
	                            "Pipe '%s'".formatted(pipe.getName()),
	                            "Unknown command variable name '%s' in struct.".formatted(binding)
	                    )
	            ));
	        }
	    }
	    
	    String normalizedCommand = command.stream()
            .map(c -> c.matches(placeholderRegex) ? "{}" : c)
            .collect(Collectors.joining("/"));

	    Set<String> requiredParams = input.isDefined()
	            ? input.getParams().stream()
	                    .filter(Param::isRequired)
	                    .map(Param::getName)
	                    .collect(Collectors.toSet())
	            : Set.of();
	
	    Set<String> headers = input.isDefined()
	            ? input.getHeaders()
	            : Set.of();
	
	    boolean hasBody = input.isDefined() && input.getBody() != null;
	
	    for(PipeSchema otherPipe: schema.getPipes()) {
	        if(otherPipe == pipe || otherPipe.getCommand().size() != command.size()
	        		|| !otherPipe.getMethod().equals(pipe.getMethod())) {
	        	
	            continue;
	        }
	
	        String otherCommand = otherPipe.getCommand().stream()
	                .map(c -> c.matches(placeholderRegex) ? "{}" : c)
	                .collect(Collectors.joining("/"));
	
	        if(!normalizedCommand.equals(otherCommand)) {
	            continue;
	        }
	
	        PipeInput otherInput = otherPipe.getInput();
	
	        Set<String> otherRequiredParams = otherInput.isDefined()
	                ? otherInput.getParams().stream()
	                        .filter(Param::isRequired)
	                        .map(Param::getName)
	                        .collect(Collectors.toSet())
	                : Set.of();
	
	        Set<String> otherHeaders = otherInput.isDefined()
	                ? otherInput.getHeaders()
	                : Set.of();
	
	        boolean otherHasBody = otherInput.isDefined()
	                && otherInput.getBody() != null;
	
	        boolean sameInput = hasBody == otherHasBody
	                && requiredParams.equals(otherRequiredParams)
	                && headers.equals(otherHeaders);
	
	        if(sameInput) {
	            result = result.merge(fail(
	                    "Pipe '%s'".formatted(pipe.getName()),
	                    "This input is equivalent to input from pipe '%s'"
	                            .formatted(otherPipe.getName())
	            ));
	        }
	    }
	    
	    return result;
	}

	private ComponentValidationResult verifyInput(FullSchema schema, String pipeName, PipeInput inputPipe, PipeStepOutput lastStepWithBody, PipeStep current, PipeStep next) {
		ComponentValidationResult result = ComponentValidationResult.ok();
		
		PipeStepOutput output = current.getOutput();
		PipeStepInput input = next.getInput();
		
		DataType dataType = null;
		String dataReference = null;
		
		if(input.getDataReference() != null) {
			result = result.merge(verifyDataReference(schema, input.getDataReference(), input.getDataType()));
		}
		
		if(input.getBodyType() == null) {
			return result;
		}
		
		if(output.getOutputBody() != null) {
			result = result.merge(verifyDataReference(schema, output.getOutputBody().getDataReference(), output.getOutputBody().getDataType()));
			
			dataType = output.getOutputBody().getDataType();
			dataReference = output.getOutputBody().getDataReference();
		}else if(!output.isSameBody() || (output.isSameBody()
				&& !(inputPipe.getBody() != null || lastStepWithBody != null))) {
			
			result = result.merge(fail(
					new ComponentValidationError(
							"Pipe %s - Step %s".formatted(pipeName, next.getName()),
							"The step expects a body, but no input or previous step provides one.".formatted(current.getName())
							)
					));
			
			return result;
		}else if(output.isSameBody()) {
			dataType = lastStepWithBody != null
					? lastStepWithBody.getOutputBody().getDataType()
					: inputPipe.getType();
			
			dataReference = lastStepWithBody != null
					? lastStepWithBody.getOutputBody().getDataReference()
					: inputPipe.getDataReference();
		}
		
		if(result.isFailure()) {
			return result;
		}
		
		StructSchema outputStruct = dataType == DataType.COLLECTION_REFERENCE
				? find(dataReference, schema.getCollections())
				: find(dataReference, schema.getStructs());
		
		StructSchema inputStruct = input.getDataType() == DataType.COLLECTION_REFERENCE
				? find(dataReference, schema.getCollections())
				: find(dataReference, schema.getStructs());
		
		for(Entry<String, String> binding: input.getBinding().entrySet()) {
			FieldSchema from = find(binding.getKey(), outputStruct.getFields());
			FieldSchema to = find(binding.getValue(), inputStruct.getFields());
			
			result = result.merge(verifyBinding(
					pipeName,
					next.getName(),
					binding.getKey(),
					binding.getValue(),
					from,
					to
				));
		}
		
		return result;
	}
	
	private ComponentValidationResult verifyInput(FullSchema schema, String pipeName, PipeInput input, PipeStep next) {
		ComponentValidationResult result = verifyDataReference(schema, input.getDataReference(), input.getType());
		
		 if((!input.isDefined() || input.getBody() == null) && next.getInput().getBodyType() != null) {
			result = result.merge(fail(
					new ComponentValidationError(
							"Pipe %s - Step %s".formatted(pipeName, next.getName()),
							"The first step expect a body but the pipe input not provide a body."
							)
					));
			
			return result;
		}
		
		PipeStepInput stepInput = next.getInput();
		
		result = result.merge(verifyDataReference(schema, stepInput.getDataReference(), stepInput.getDataType()));
		
		if(result.isFailure()) {
			return result;
		}
		
		StructSchema inputStruct = input.getType() == DataType.COLLECTION_REFERENCE
				? find(input.getDataReference(), schema.getCollections())
				: find(input.getDataReference(), schema.getStructs());
		
		StructSchema stepInputStruct = input.getType() == DataType.COLLECTION_REFERENCE
				? find(stepInput.getDataReference(), schema.getCollections())
				: find(stepInput.getDataReference(), schema.getStructs());
		
		for(Entry<String, String> binding: stepInput.getBinding().entrySet()) {
			FieldSchema from = find(binding.getKey(), inputStruct.getFields());
			FieldSchema to = find(binding.getValue(), stepInputStruct.getFields());
			
			result = result.merge(verifyBinding(
					pipeName,
					next.getName(),
					binding.getKey(),
					binding.getValue(),
					from,
					to
				));
		}
		
		if( next.getInput().getType() == InputType.STREAM) {
			result = result.merge(fail(
					new ComponentValidationError(
							"Pipe %s - Step %s".formatted(pipeName, next.getName()),
							"The step expects a stream of values, but the input will provide just a value."
							)
					));
		}
		
		return result;
	}
	
	private ComponentValidationResult verifyOutputType(String pipeName, String stepName, OutputType last, PipeStepOutput current, PipeStepInput next) {
		ComponentValidationResult result = ok();
		
		if(next.getType() == InputType.UNI) {
			if(current.getType() == OutputType.STREAM || (current.getType() == OutputType.SAME && last == OutputType.STREAM)) {
				result = result.merge(fail(
						new ComponentValidationError(
								"Pipe %s - Step %s".formatted(pipeName, stepName),
								"The step expects a value, but the previews step provide a stream."
								)
						));
			}
		}else if(next.getType() == InputType.STREAM) {
			if(current.getType() == OutputType.UNI || (current.getType() == OutputType.SAME && (last == null || last == OutputType.UNI))) {
				result = result.merge(fail(
						new ComponentValidationError(
								"Pipe %s - Step %s".formatted(pipeName, stepName),
								"The step expects a stream, but the input or previous step provides just a value."
								)
						));
			}
		}
		
		return result;
	}
	
	private ComponentValidationResult verifyBinding(String pipeName, String stepName, String pathFrom, String pathTo, FieldSchema from, FieldSchema to) {
		ComponentValidationResult result = ok();
		
		if((from == null || to == null) || !from.getType().getClass().isInstance(to.getType())) {
			result = result.merge(fail(
					new ComponentValidationError(
							"Pipe '%s' - Step '%s'".formatted(pipeName, stepName),
							"Cannot binding '%s' to '%s'".formatted(pathFrom, pathTo)
							)
					));
			
			return result;
		}
		
		if(from.getType() instanceof StructType structType) {
			StructSchema structFrom = structType.getStructSchema();
			StructSchema StructTo = ((StructType) to.getType()).getStructSchema();
			
			result = result.merge(verifyBinding(pipeName, stepName, structFrom, StructTo));
		}else if(from.getType() instanceof ArrayType arrayFrom) {
			ArrayType toArray = (ArrayType) to.getType();
			
			if(!arrayFrom.getSubType().getClass().isInstance(toArray.getSubType())) {
				result = result.merge(fail(
						new ComponentValidationError(
								"Pipe '%s' - Step '%s'".formatted(pipeName, stepName),
								"Cannot binding '%s' to '%s'.".formatted(from.getName(), to.getName())
								)
						));
				
				return result;
			}
			
			if(arrayFrom.getSubType() instanceof StructType structType) {
				StructSchema structFrom = structType.getStructSchema();
				StructSchema structTo = ((StructType) toArray.getSubType()).getStructSchema();
				
				result = result.merge(verifyBinding(pipeName, stepName, structFrom, structTo));
			}
		}
		
		return result;
	}
	
	private ComponentValidationResult verifyBinding(String pipeName, String stepName, StructSchema structFrom, StructSchema structTo) {
		ComponentValidationResult result = ok();
		
		for(FieldSchema to: structTo.getFields()) {
			FieldSchema from = find(to.getName(), structFrom.getFields());
			
			if(from == null) {
				continue;
			}
			
			if(!to.getType().getClass().isInstance(from.getType())) {
				result = result.merge(fail(
						new ComponentValidationError(
								"Pipe '%s' - Step '%s'".formatted(pipeName, stepName),
								"Cannot binding '%s' to '%s'".formatted(from.getName(), to.getName())
								)
						));
				
				continue;
			}
			
			if(from.getType() instanceof StructType structType) {
				StructSchema nestedFrom = structType.getStructSchema();
				StructSchema nestedTo = ((StructType) to.getType()).getStructSchema();
				
				result = result.merge(verifyBinding(pipeName, stepName, nestedFrom, nestedTo));
			}else if(to.getType() instanceof ArrayType toArray) {
				ArrayType arrayFrom = (ArrayType) from.getType();
				
				if(!toArray.getSubType().getClass().isInstance(arrayFrom.getSubType())) {
					result = result.merge(fail(
							new ComponentValidationError(
									"Pipe '%s' - Step '%s'".formatted(pipeName, stepName),
									"Cannot binding '%s' to '%s'.".formatted(from.getName(), to.getName())
									)
							));
					
					continue;
				}
				
				if(toArray.getSubType() instanceof StructType structType) {
					StructSchema nestedTo = structType.getStructSchema();
					StructSchema nestedFrom = ((StructType) arrayFrom.getSubType()).getStructSchema();
					
					result = result.merge(verifyBinding(pipeName, stepName, nestedFrom, nestedTo));
				}
			}
		}
		
		return result;
	}

	private ComponentValidationResult verifyDataReference(FullSchema schema, String dataReference, DataType type) {
		if(type == DataType.COLLECTION_REFERENCE) {
			if(find(dataReference, schema.getCollections()) == null) {
				return fail(
						new ComponentValidationError(
								"Data reference in step input",
								"The collection '" + dataReference + "' does not found"
							)
						);
			}
		}else if(find(dataReference, schema.getStructs()) == null) {
			return fail(
					new ComponentValidationError(
							"Data reference in step input",
							"The struct '" + dataReference + "' does not found"
						)
					);
		}
		
		return ComponentValidationResult.ok();
	}
	
	private <T extends StructSchema> T find(String name, Collection<T> source) {
		return source.stream()
				.filter(s -> s.getName().equals(name))
				.findFirst()
				.orElse(null);
	}
	
	private FieldSchema find(String path, Set<FieldSchema> fields) {
		String[] parts = path.split("\\.");
		
		FieldSchema field = fields.stream()
				.filter(f -> f.getName().equals(parts[0]))
				.findFirst()
				.orElse(null);
		
		if(field == null) {
			return null;
		}
		
		if(parts.length == 1) {
			return field;
		}
		
		if(field.getType() instanceof StructType structType && parts.length > 1) {
			return find(
					String.join(".", Arrays.copyOfRange(parts, 1, parts.length)),
					structType.getStructSchema().getFields()
					);
		}
		
		return null;
	}
	
}
