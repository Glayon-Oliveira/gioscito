package com.lmlasmo.gioscito.scheme.constraint.support;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.scheme.constraint.SizeConstraint;

public class SizeContentValidatorFactory implements ConstraintContentValidatorFactory {
	
	@Override
	public FieldConstraintContentValidator create(FieldScheme fieldScheme) {
		String fieldName = fieldScheme.getName();
		
		SizeConstraint size = fieldScheme.getConstraints().stream()
				.filter(SizeConstraint.class::isInstance)
				.map(SizeConstraint.class::cast)
				.findFirst()
				.get();
		
		int min = size.getMin();
		int max = size.getMax();
		
		return value -> {
			if(value == null) return FieldValidationResult.ok();
			
			int length = value.toString().length();
			
			if(length < min || length > max) {
				return FieldValidationResult.fail(
						new FieldValidationError(
								fieldName,
								"The length must be between %d and %d".formatted(min, max) 
								));
			}
			
			
			return FieldValidationResult.ok();
		};
	}

	@Override
	public boolean supports(FieldConstraint constraint) {
		return constraint instanceof SizeConstraint;
	}

}
