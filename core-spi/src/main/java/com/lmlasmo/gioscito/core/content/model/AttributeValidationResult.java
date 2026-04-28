package com.lmlasmo.gioscito.core.content.model;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class AttributeValidationResult {
	
	@NonNull private Set<AttributeValidationError> errors;
	
	public boolean successful() {
		return errors.isEmpty();
	}
	
	public boolean failure() {
		return !errors.isEmpty();
	}
	
	public AttributeValidationResult merge(AttributeValidationResult result) {
		Set<AttributeValidationError> errors = new LinkedHashSet<>(getErrors());
		errors.addAll(result.getErrors());
		
		return new AttributeValidationResult(errors);
	}
	
	public static AttributeValidationResult ok() {
		return new AttributeValidationResult(Set.of());
	}
	
	public static AttributeValidationResult fail(AttributeValidationError... errors) {
		return fail(Set.of(errors));
	}
	
	public static AttributeValidationResult fail(Collection<AttributeValidationError> errors) {
		return new AttributeValidationResult(Set.copyOf(errors));
	}

}
