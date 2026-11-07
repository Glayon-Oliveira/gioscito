package com.lmlasmo.gioscito.schema.property.support;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.content.CollectionContentValidationException;
import com.lmlasmo.gioscito.core.flow.content.FieldValidationError;
import com.lmlasmo.gioscito.core.flow.content.FieldValidationResult;

public class UpdateNotAllowedException extends CollectionContentValidationException {

	private static final long serialVersionUID = 1L;
	
	public UpdateNotAllowedException(Set<String> lockedFields) {
		super(buildResults(lockedFields));
	}

	private static Collection<FieldValidationResult> buildResults(Set<String> lockedFields) {
		Set<FieldValidationResult> results = new LinkedHashSet<>();
		
		for(String field: lockedFields) {
			results.add(
				FieldValidationResult.fail(
					new FieldValidationError(field, "Cannot be updated")
					)
				);
		}
		
		return results;
	}

}
