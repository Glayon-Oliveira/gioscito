package com.lmlasmo.gioscito.schema.template;

import com.lmlasmo.gioscito.core.flow.PipeStepExecutor;
import com.lmlasmo.gioscito.core.flow.PipeStepExecutorFactory;
import com.lmlasmo.gioscito.core.schema.PipeStep;

public class StatusExecutorStepFactory implements PipeStepExecutorFactory {

	@Override
	public String getTemplateName() {
		return "STATUS";
	}

	@Override
	public PipeStepExecutor create(PipeStep step) {
		if(step instanceof StatusStep statusStep) {
			return statusStep;
		}
		
		throw new IllegalArgumentException("The step " + step.getClass() + " is not accepted.");
	}
	
	
}
