package com.lmlasmo.gioscito.scheme.type.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.FieldSchemeValidator;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;
import com.lmlasmo.gioscito.scheme.type.CollectionReferenceType;

public class CollectionReferenceSchemeValidator implements FieldSchemeValidator {

	@Override
	public ComponentValidationResult validate(FullScheme scheme) {
		ComponentValidationResult result = verifyStructs(scheme.getStructs());
		
		if(result.isFailure()) {
			return result;
		}
		
		result = scheme.getCollections()
				.stream()
				.flatMap(c -> c.getFields().stream())
				.map(f -> validate(scheme, f))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		return result;
	}

	@Override
	public ComponentValidationResult validate(FullScheme scheme, FieldScheme fieldScheme) {
		ComponentValidationResult result = verifyStructs(scheme.getStructs());
		
		if(result.isSuccessful() && fieldScheme.getType() instanceof CollectionReferenceType reference) {
			boolean hasCollection = scheme.getCollections()
					.stream()
					.anyMatch(c -> reference.getCollectionName().equals(c.getName()));
			
			if(!hasCollection) {
				result = ComponentValidationResult.fail(new ComponentValidationError(
						"Collection Reference", "Collection '%s' not found".formatted(reference.getCollectionName()))
						);
			}
		}
		
		return result;
	}
	
	private ComponentValidationResult verifyStructs(Set<StructScheme> structs) {
		for(StructScheme struct: structs) {
			boolean hasReference = struct.getFields()
					.stream()
					.anyMatch(f -> f.getType() instanceof CollectionReferenceType);
			
			if(hasReference) {
				return ComponentValidationResult.fail(new ComponentValidationError(
						"Collection Reference", "Collection reference cannot be defined in structs")
						);
			}
		}
		
		return ComponentValidationResult.ok();
	}
	
}