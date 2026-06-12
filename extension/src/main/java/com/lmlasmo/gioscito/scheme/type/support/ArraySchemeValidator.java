package com.lmlasmo.gioscito.scheme.type.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.FieldSchemeValidator;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ArraySchemeValidator implements FieldSchemeValidator {
	
	@NonNull private ComponentValidatorRegistry registry;

	@Override
	public ComponentValidationResult validate(FullScheme fullScheme) {
		ComponentValidationResult collectionResult = fullScheme.getCollections()
				.stream()
				.flatMap(c -> c.getFields().stream())
				.filter(f -> f.getType() instanceof ArrayType)
				.map(f -> validate(fullScheme, f))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		ComponentValidationResult structResult = fullScheme.getStructs()
				.stream()
				.flatMap(t -> t.getFields().stream())
				.filter(f -> f.getType() instanceof ArrayType)
				.map(f -> validate(fullScheme, f))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		return collectionResult.merge(structResult);
	}

	@Override
	public ComponentValidationResult validate(FullScheme scheme, FieldScheme fieldScheme) {
		if(fieldScheme.getType() instanceof ArrayType arrayType) {
			FieldScheme pseudeFieldScheme = new FieldScheme(
					fieldScheme.getName(),
					arrayType.getSubType(), 
					fieldScheme.getProperties(),
					fieldScheme.getConstraints()
				);
			
			ComponentValidationResult result = registry.getValidators().stream()
					.filter(FieldSchemeValidator.class::isInstance)
					.map(FieldSchemeValidator.class::cast)
					.map(v -> v.validate(scheme, pseudeFieldScheme))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			if(result.isFailure()) {
				ComponentValidationError error = new ComponentValidationError(
						"Field '" + fieldScheme.getName() + "'",
						"Validation of subtype '" + arrayType.getSubType().getName() + " 'is failure"
					);
				
				return new ComponentValidationResult(Set.of(error))
						.merge(result);
			}
		}
		
		return ComponentValidationResult.ok();
	}

}
