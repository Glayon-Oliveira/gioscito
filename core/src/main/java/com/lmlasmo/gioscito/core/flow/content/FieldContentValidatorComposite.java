package com.lmlasmo.gioscito.core.flow.content;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class FieldContentValidatorComposite {

	@NonNull private String name;
	
	@NonNull private Set<FieldPropertyContentValidator> propertyValidators;
	@NonNull private Set<FieldConstraintContentValidator> constraintValidators;
	
	public FieldValidationResult validateProperties(Object value) {
		return propertyValidators.stream()
				.map(v -> v.validate(value))
				.reduce(FieldValidationResult.ok(), FieldValidationResult::merge);
	}
	
	public FieldValidationResult validateProperties(SetterElement setter) {
		return propertyValidators.stream()
				.map(v -> v.validate(setter))
				.reduce(FieldValidationResult.ok(), FieldValidationResult::merge);
	}
	
	public FieldValidationResult validateConstraints(Object value) {
		return constraintValidators.stream()
				.map(v -> v.validate(value))
				.reduce(FieldValidationResult.ok(), FieldValidationResult::merge);
	}
	
	public FieldValidationResult validateConstraints(SetterElement setter) {
		return constraintValidators.stream()
				.map(v -> v.validate(setter))
				.reduce(FieldValidationResult.ok(), FieldValidationResult::merge);
	}
	
}
