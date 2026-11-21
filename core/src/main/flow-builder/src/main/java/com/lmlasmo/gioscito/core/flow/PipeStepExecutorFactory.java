package com.lmlasmo.gioscito.core.flow;

import com.lmlasmo.gioscito.core.schema.PipeStep;

public interface PipeStepExecutorFactory {

	public String getTemplateName();
	
	public PipeStepExecutor create(PipeStep step);
	
}
