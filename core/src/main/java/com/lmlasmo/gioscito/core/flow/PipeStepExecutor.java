package com.lmlasmo.gioscito.core.flow;

import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput;

public interface PipeStepExecutor {
	
	public String getName();
	
	public PipeStepInput getInput();
	
	public PipeStepOutput getOutput();
	
	public ReactivePublisher<? extends ContentDefinition> exec(ReactivePublisher<? extends ContentDefinition> publisher);
	
}
