package com.lmlasmo.gioscito.schema.template;

import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.fail;
import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.ok;

import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.schema.DataType;
import com.lmlasmo.gioscito.core.schema.PipeInput.BodyType;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput.OutputBody;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput.OutputType;
import com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult;
import com.lmlasmo.gioscito.core.schema.compiler.StepTemplate;

public class CRUDTemplate implements StepTemplate {

	@Override
	public String getName() {
		return "CRUD";
	}
	
	@Override
	public boolean handlesInput() {
		return true;
	}

	@Override
	public PipeComponentResult<PipeStep> create(String stepName, PipeStepInput input, Map<String, Object> pipeStep) {
		PipeComponentResult<PipeStep> result = ok(null);
		
		String dataReference = null;
		
		if(pipeStep.containsKey("collection")) {
			Object value = pipeStep.remove("collection");
			
			if(value != null) {
				dataReference = value.toString();
			}
		}else {
			result = result.merge(fail(
					"Step %s - Template 'CRUD'".formatted(stepName),
					"The 'collection' not found." 
					));
		}
		
		if(dataReference == null && result.isSuccessful()) {
			result = result.merge(fail(
					"Step %s - Template 'CRUD'".formatted(stepName),
					"The 'collection' cannot be null." 
					));
		}
		
		Object operation = null;
		
		if(pipeStep.containsKey("operation")) {
			operation = pipeStep.remove("operation");
			
			if(operation == null) {
				result = result.merge(fail(
						"Step %s - Template 'CRUD'".formatted(stepName),
						"The 'operation' cannot be null." 
						));
			}
		}else {
			result = result.merge(fail(
					"Step %s - Template 'CRUD'".formatted(stepName),
					"The 'operation' not found." 
					));
		}
		
		if(result.isFailure()) {
			return result;
		}
		
		return switch(operation.toString().toUpperCase()) {
			case "CREATE" -> resolveCreateOperator(stepName, dataReference, pipeStep);
			case "UPDATE" -> resolveUpdateOperator(stepName, dataReference, pipeStep);
			case "FIND" -> resolveFindOperator(stepName, dataReference, pipeStep);
			case "DELETE" -> resolveDeleteOperator(stepName, dataReference, pipeStep);
			default -> result.merge(fail(
					"Step %s - Template 'CRUD'".formatted(stepName),
					"The 'operation' must be a operation between 'CREATE', 'UPDATE', 'FIND' and 'DELETE'."
					));
		};
	}
	
	private PipeComponentResult<PipeStep> resolveCreateOperator(String stepName, String dataReference, Map<String, Object> pipeStep) {
		PipeStepInput input = new PipeStepInput(dataReference, DataType.COLLECTION_REFERENCE, BodyType.NORMAL);
		OutputBody outputBody = new OutputBody(input.getDataReference(), input.getDataType(), BodyType.NORMAL);
		PipeStepOutput output = new PipeStepOutput(OutputType.UNI, outputBody);
		
		return ok(new CRUDCreateStep(stepName, input, output));
	}
	
	private PipeComponentResult<PipeStep> resolveUpdateOperator(String stepName, String dataReference, Map<String, Object> pipeStep) {
		PipeStepInput input = new PipeStepInput(dataReference, DataType.COLLECTION_REFERENCE, BodyType.UPDATE);
		OutputBody outputBody = new OutputBody(input.getDataReference(), input.getDataType(), BodyType.NORMAL);
		
		PipeStepOutput emptyOutput = new PipeStepOutput();
		PipeStepOutput output = new PipeStepOutput(OutputType.UNI, outputBody);
		
		return resolveBy(stepName, "UPDATE", pipeStep, (usingQuery, errorWhenNotFound) ->
			new CRUDUpdateStep(stepName, usingQuery, !usingQuery, errorWhenNotFound, input, usingQuery ? emptyOutput : output)
			);
	}
	
	private PipeComponentResult<PipeStep> resolveFindOperator(String stepName, String dataReference, Map<String, Object> pipeStep) {
		PipeStepInput input = new PipeStepInput(dataReference, DataType.COLLECTION_REFERENCE, null);
		OutputBody outputBody = new OutputBody(input.getDataReference(), input.getDataType(), BodyType.NORMAL);
		Function<Boolean, PipeStepOutput> output = (v) -> new PipeStepOutput(v ? OutputType.UNI : OutputType.STREAM, outputBody);
		
		return resolveBy(stepName, "FIND", pipeStep, (usingQuery, errorWhenNotFound) -> new CRUDFindStep(stepName, usingQuery, !usingQuery, errorWhenNotFound, input, output.apply(!usingQuery)));
	}
	
	private PipeComponentResult<PipeStep> resolveDeleteOperator(String stepName, String dataReference, Map<String, Object> pipeStep) {
		PipeStepInput input = new PipeStepInput(dataReference, DataType.COLLECTION_REFERENCE, null);
		PipeStepOutput output = new PipeStepOutput();
		
		return resolveBy(stepName, "DELETE", pipeStep, (usingQuery, errorWhenNotFound) -> new CRUDDeleteStep(stepName, usingQuery, !usingQuery, errorWhenNotFound, input, output));
	}
	
	private PipeComponentResult<PipeStep> resolveBy(String stepName, String operator, Map<String, Object> pipeStep, BiFunction<Boolean, Boolean, PipeStep> func) {
		String type = null;
		boolean errorWhenNotFound = true;
		
		if(pipeStep.containsKey("by")) {
			Object value = pipeStep.get("by");
			
			if(value == null) {
				return fail(
						"Step %s - Template 'CRUD' - %s".formatted(stepName, operator),
						"The 'by' cannot be null."
						);
			}
			
			type = value.toString();
		}
		
		if(type.equals("query")) {
			return ok(func.apply(true, errorWhenNotFound));
		}else if(type.equals("id")) {
			if(pipeStep.containsKey("not_found_error")) {
				Object value = pipeStep.get("not_found_error");
				
				if(!(value instanceof Boolean)) {
					return fail(
							"Step %s - Template 'CRUD' - %s".formatted(stepName, operator),
							"The 'not_found_error' must be boolean."
							);
				}
				
				errorWhenNotFound = Boolean.valueOf(value.toString());
			}
			
			return ok(func.apply(false, errorWhenNotFound));
		}
		
		return fail(
				"Step %s - Template 'CRUD' - %s".formatted(stepName, operator),
				"The 'by' accept only 'query' or 'id'."
				);
	}

}
