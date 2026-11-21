package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.Map;

import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;

public interface StepTemplate {

	public String getName();
	
	public PipeComponentResult<PipeStep> create(String stepName, PipeStepInput input, Map<String, Object> pipeStep);
	
	public default boolean handlesInput() {
		return false;
	}
	
}
