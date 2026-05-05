package com.lmlasmo.gioscito.core.content.model;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class FieldValidationResult {
	
	@NonNull private Set<FieldValidationError> errors;
	
	public boolean successful() {
		return errors.isEmpty();
	}
	
	public boolean failure() {
		return !errors.isEmpty();
	}
	
	public FieldValidationResult merge(FieldValidationResult result) {
		Set<FieldValidationError> errors = new LinkedHashSet<>(this.errors);
		errors.addAll(result.getErrors());
		
		return new FieldValidationResult(errors);
	}
	
	public static FieldValidationResult ok() {
		return new FieldValidationResult(Set.of());
	}
	
	public static FieldValidationResult fail(FieldValidationError... errors) {
		return fail(Set.of(errors));
	}
	
	public static FieldValidationResult fail(Collection<FieldValidationError> errors) {
		return new FieldValidationResult(Set.copyOf(errors));
	}
	
}
