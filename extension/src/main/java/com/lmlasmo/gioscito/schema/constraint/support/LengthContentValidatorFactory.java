package com.lmlasmo.gioscito.schema.constraint.support;

import java.util.Collection;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.schema.constraint.LengthConstraint;

public class LengthContentValidatorFactory implements ConstraintContentValidatorFactory {
	
	@Override
	public FieldConstraintContentValidator create(FieldSchema fieldSchema) {
		String fieldName = fieldSchema.getName();
		
		LengthConstraint length = fieldSchema.getConstraints().stream()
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
	public Set<NestedContentOption> nestedOptions() {
		return Set.of(NestedContentOption.ON_ARRAY);
	}

}
