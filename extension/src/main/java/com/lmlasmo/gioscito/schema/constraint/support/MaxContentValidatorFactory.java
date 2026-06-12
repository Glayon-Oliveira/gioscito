package com.lmlasmo.gioscito.schema.constraint.support;

import static com.lmlasmo.gioscito.schema.constraint.support.NumberConstraintHelper.NUMERIC_REGEX;
import static com.lmlasmo.gioscito.schema.constraint.support.NumberConstraintHelper.toBigDecimal;

import java.math.BigDecimal;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.schema.constraint.MaxConstraint;

public class MaxContentValidatorFactory implements ConstraintContentValidatorFactory {

	@Override
	public FieldConstraintContentValidator create(FieldSchema fieldSchema) {
		String fieldName = fieldSchema.getName();
		
		MaxConstraint max = fieldSchema.getConstraints().stream()
				.filter(MaxConstraint.class::isInstance)
				.map(MaxConstraint.class::cast)
				.findFirst()
				.get();
		
		return value -> {
			if(value == null) return FieldValidationResult.ok();
			
			boolean isValid = false;
			
			if(value instanceof Number numberValue) {
				isValid = isLessOrEqualThan(numberValue, max.getValue());
			}else if(value instanceof String str && str.matches(NUMERIC_REGEX)) {
				isValid = isLessOrEqualThan(new BigDecimal(str), max.getValue());
			}else {
				return FieldValidationResult.fail(
						new FieldValidationError(fieldName, "It was not possible to compare the value " + value)
						);
			}
			
			return isValid 
					? FieldValidationResult.ok()
					: FieldValidationResult.fail(
							new FieldValidationError(fieldName, "The value %s is greater than %s".formatted(value, max.getValue()))
							);
		};
	}

	@Override
	public boolean supports(FieldConstraint constraint) {
		return constraint instanceof MaxConstraint;
	}
	
	private static boolean isLessOrEqualThan(Number target, Number reference) {
		return toBigDecimal(target).compareTo(toBigDecimal(reference)) <=0;
	}
	
}
