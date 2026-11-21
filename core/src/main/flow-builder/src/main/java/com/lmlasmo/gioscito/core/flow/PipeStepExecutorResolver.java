package com.lmlasmo.gioscito.core.flow;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.schema.PipeStep;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PipeStepExecutorResolver {

	 @NonNull private PipeStepExecutorFactoryRegistry registry;
	 
	 public PipeStepExecutorResolver(@NonNull GioscitoContext context) {
		this(context.getPipeStepExecutorFactoryRegistry());
	}
	 
	 public PipeStepExecutor resolve(PipeStep step) {
		 String templateName = step.getTemplateName();
		 
		 PipeStepExecutorFactory factory = registry.getFactories()
				 .stream()
				 .filter(f -> f.getTemplateName().equals(templateName))
				 .findFirst()
				 .orElseThrow(() -> 
				 	new IllegalStateException("Factory to template '%s' not found".formatted(templateName)
				 	));
		 
		 return factory.create(step);
	 }
	
}
