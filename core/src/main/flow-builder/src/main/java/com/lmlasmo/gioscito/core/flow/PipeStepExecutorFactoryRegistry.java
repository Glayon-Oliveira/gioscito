package com.lmlasmo.gioscito.core.flow;

import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class PipeStepExecutorFactoryRegistry extends CloseableRegistry {

	public Set<PipeStepExecutorFactory> getFactories() {
		return super.get(PipeStepExecutorFactory.class);
	}
	
	public PipeStepExecutorFactoryRegistry addFactory(PipeStepExecutorFactory factory) {
		super.add(factory, PipeStepExecutorFactory.class);
		return this;
	}
	
}
