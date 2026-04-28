package com.lmlasmo.gioscito.core.content;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;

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
	
	public FieldValidationResult validateConstraints(Object value) {
		return constraintValidators.stream()
				.map(v -> v.validate(value))
				.reduce(FieldValidationResult.ok(), FieldValidationResult::merge);
	}
	
}
