package com.lmlasmo.gioscito.core.schema;

import java.util.Set;

public interface PipeStep {
	
	public String getName();
	public String getTemplateName();
	public PipeStepInput getInput();
	public PipeStepOutput getOutput();
	
	public default Set<PipeStepProperty> getProperties() {
		return Set.of();
	}
	
	public default PipeStepProperty getProperty(String name) {
		return getProperties().stream()
				.filter(p -> p.getName().equals(name))
				.findFirst()
				.orElse(null);
	}
	
}
