package com.lmlasmo.gioscito.core.scheme.compiler.postprocess;

import java.util.LinkedHashSet;
import java.util.Set;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ComponentValidationResult {

	@NonNull private Set<ComponentValidationError> errors;
	
	public boolean isSuccessful() {
		return errors.isEmpty();
	}
	
	public boolean isFailure() {
		return !isSuccessful();
	}
	
	public ComponentValidationResult merge(ComponentValidationResult result) {
		Set<ComponentValidationError> errors = new LinkedHashSet<>();
		errors.addAll(this.errors);
		errors.addAll(result.getErrors());
		
		return new ComponentValidationResult(errors);
	}
	
	public static ComponentValidationResult ok() {
		return new ComponentValidationResult(Set.of());
	}
	
	public static ComponentValidationResult fail(ComponentValidationError error) {
		return new ComponentValidationResult(Set.of(error));
	}
	
}
