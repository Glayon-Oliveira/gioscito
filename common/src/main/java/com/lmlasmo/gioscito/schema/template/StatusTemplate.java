package com.lmlasmo.gioscito.schema.template;

import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.fail;
import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.ok;

import java.util.Map;

import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput;
import com.lmlasmo.gioscito.core.schema.PipeStepInput.InputType;
import com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult;
import com.lmlasmo.gioscito.core.schema.compiler.StepTemplate;

import lombok.Getter;

@Getter
public class StatusTemplate implements StepTemplate {

	private final String name = "STATUS";

	@Override
	public PipeComponentResult<PipeStep> create(String stepName, PipeStepInput input, Map<String, Object> pipeStep) {
		PipeComponentResult<PipeStep> result = ok(null);
		
		Integer status = null;
		Integer emptyStatus = null;
		Integer errorStatus = null;
		
		if(pipeStep.containsKey("status")) {
			Object value = pipeStep.get("status");
			
			PipeComponentResult<Integer> statusResult = parseStatus(stepName, value);
			
			if(statusResult.isSuccessful()) {
				status = statusResult.getValue();
			}else {
				result = result.merge(fail(statusResult.getErrors()));
			}
		}
		
		if(pipeStep.containsKey("empty_status")) {
			Object value = pipeStep.get("empty_status");
			
			PipeComponentResult<Integer> statusResult = parseStatus(stepName, value);
			
			if(statusResult.isSuccessful()) {
				emptyStatus = statusResult.getValue();
			}else {
				result = result.merge(fail(statusResult.getErrors()));
			}
		}
		
		if(pipeStep.containsKey("error_status")) {
			Object value = pipeStep.get("error_status");
			
			PipeComponentResult<Integer> statusResult = parseStatus(stepName, value);
			
			if(statusResult.isSuccessful()) {
				errorStatus = statusResult.getValue();
			}else {
				result = result.merge(fail(statusResult.getErrors()));
			}
		}
		
		if(result.isFailure()) {
			return result;
		}
		
		PipeStepInput stepInput = new PipeStepInput(InputType.EITHER);
		PipeStepOutput stepOutput = new PipeStepOutput(true);
		
		return ok(new StatusStep(stepName, stepInput, stepOutput, status, emptyStatus, errorStatus));
	}
	
	@Override
	public boolean handlesInput() {
		return true;
	}
	
	private PipeComponentResult<Integer> parseStatus(String stepName, Object value) {
		PipeComponentResult<Integer> result = ok(null);
		
		PipeComponentResult<Integer> failed = fail(
				"Step %s - Template 'STATUS'".formatted(stepName),
				"The 'status' must be a integer between 100 and 999."
				);
		
		if(value != null) {
			try {
				Integer status = Integer.parseInt(value.toString());
				
				if(Integer.toString(status).length() != 3) {
					result = result.merge(failed);
				}
				
				result = ok(status);
			}catch(Exception e) {
				result = result.merge(failed);
			}
		}
		
		return result;
	}

}
