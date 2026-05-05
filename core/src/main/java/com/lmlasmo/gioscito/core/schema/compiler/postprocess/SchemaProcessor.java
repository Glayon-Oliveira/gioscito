package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.util.PreValidator;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SchemaProcessor {
	
	@NonNull private ComponentValidatorRegistry validatorRegistry;
	@NonNull private ComponentTransformerRegistry transformerRegistry;
	
	public FullSchema process(@NonNull FullSchema schema) {
		FullSchema transformed = transform(schema, true, transformerRegistry.getTransformers());
		
		validate(schema);
		
		return transform(transformed, false, transformerRegistry.getTransformers());	
	}
	
	private FullSchema transform(FullSchema schema, boolean preValidator, Set<ComponentTransformer> transformers) {
		FullSchema transformed = schema;
		
		for(ComponentTransformer transformer: transformers) {
			boolean isPresent = transformer.getClass().isAnnotationPresent(PreValidator.class);
			
			if(preValidator) {
				if(isPresent) {
					transformed = transformer.transform(transformed);
				}
			}else if(!isPresent){
				transformed = transformer.transform(transformed);
			}
		}
		
		return transformed;	
	}
	
	private void validate(FullSchema fullSchema) {
		ComponentValidationResult result = validatorRegistry.getValidators().stream()
				.map(v -> v.validate(fullSchema))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		if(result.isFailure()) {
			throw new FullSchemaValidationException(result.getErrors());
		}
	}
	
}
