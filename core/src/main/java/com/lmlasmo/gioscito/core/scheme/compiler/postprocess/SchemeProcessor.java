package com.lmlasmo.gioscito.core.scheme.compiler.postprocess;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.util.PreValidator;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SchemeProcessor {
	
	@NonNull private ComponentValidatorRegistry validatorRegistry;
	@NonNull private ComponentTransformerRegistry transformerRegistry;
	
	public FullScheme process(@NonNull FullScheme scheme) {
		FullScheme transformed = transformStructReferences(scheme);
		transformed = transform(transformed, true, transformerRegistry.getTransformers());
		
		validate(transformed);
		
		return transform(transformed, false, transformerRegistry.getTransformers());	
	}
	
	private FullScheme transformStructReferences(FullScheme scheme) {
		StructReferenceTransformer transformer = new StructReferenceTransformer();
		
		return transformer.transform(scheme);
	}
	
	private FullScheme transform(FullScheme scheme, boolean preValidator, Set<ComponentTransformer> transformers) {
		FullScheme transformed = scheme;
		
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
	
	private void validate(FullScheme fullScheme) {
		ComponentValidationResult result = validatorRegistry.getValidators().stream()
				.map(v -> v.validate(fullScheme))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		if(result.isFailure()) {
			throw new FullSchemeValidationException(result.getErrors());
		}
	}
	
}
