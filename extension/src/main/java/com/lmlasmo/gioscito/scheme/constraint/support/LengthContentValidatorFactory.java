package com.lmlasmo.gioscito.scheme.constraint.support;

import java.util.Collection;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.scheme.constraint.LengthConstraint;

public class LengthContentValidatorFactory implements ConstraintContentValidatorFactory {
	
	@Override
	public FieldConstraintContentValidator create(FieldScheme fieldScheme) {
		String fieldName = fieldScheme.getName();
		
		LengthConstraint length = fieldScheme.getConstraints().stream()
				.filter(LengthConstraint.class::isInstance)
				.map(LengthConstraint.class::cast)
				.findFirst()
				.get();
		
		int min = length.getMin();
		int max = length.getMax();
		
		return value -> {
			if(value == null) return FieldValidationResult.ok();
			
			if(value instanceof Collection<?> array) {
				if(array.size() < min || array.size() > max) {
					return FieldValidationResult.fail(
							new FieldValidationError(
									fieldName,
									"The array length must be between %d and %d".formatted(min, max) 
									));
				}
			}
			
			return FieldValidationResult.ok();
		};
	}

	@Override
	public boolean supports(FieldConstraint constraint) {
		return constraint instanceof LengthConstraint;
	}
	
	@Override
	public Set<ContentInnerOption> innerOptions() {
		return Set.of(ContentInnerOption.ON_ARRAY);
	}

}
