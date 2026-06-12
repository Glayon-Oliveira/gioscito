package com.lmlasmo.gioscito.scheme.type.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.FieldSchemeValidator;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;
import com.lmlasmo.gioscito.scheme.type.StructReferenceType;

public class StructReferenceSchemeValidator implements FieldSchemeValidator {
	
	@Override
	public ComponentValidationResult validate(FullScheme fullScheme) {
		ComponentValidationResult collectionResult = fullScheme.getCollections()
				.stream()
				.flatMap(c -> c.getFields().stream())
				.filter(f -> f.getType() instanceof StructReferenceType)
				.map(f -> validate(fullScheme, f))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		ComponentValidationResult structResult = fullScheme.getStructs()
				.stream()
				.flatMap(c -> c.getFields().stream())
				.filter(f -> f.getType() instanceof StructReferenceType)
				.map(f -> validate(fullScheme, f))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		return collectionResult.merge(structResult);
	}

	@Override
	public ComponentValidationResult validate(FullScheme scheme, FieldScheme fieldScheme) {
		if(fieldScheme.getType() instanceof StructReferenceType structType) {
			boolean existsReference = scheme.getStructs()
					.stream()
					.map(StructScheme::getName)
					.anyMatch(structType.getStructName()::equals);
			
			if(!existsReference) {
				ComponentValidationError error = new ComponentValidationError(
						"Field '"+ fieldScheme.getName() +"'",
						"Struct '" + structType.getStructName() + "' not found"
						);
				
				return new ComponentValidationResult(Set.of(error));
			}
		}
		
		return ComponentValidationResult.ok();
	}

}
