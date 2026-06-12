package com.lmlasmo.gioscito.scheme.constraint.support;

import static com.lmlasmo.gioscito.scheme.constraint.support.NumberConstraintHelper.NUMERIC_REGEX;
import static com.lmlasmo.gioscito.scheme.constraint.support.NumberConstraintHelper.toBigDecimal;

import java.math.BigDecimal;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.scheme.constraint.MinConstraint;

public class MinContentValidatorFactory implements ConstraintContentValidatorFactory {

	@Override
	public FieldConstraintContentValidator create(FieldScheme fieldScheme) {
		String fieldName = fieldScheme.getName();
		
		MinConstraint min = fieldScheme.getConstraints().stream()
				.filter(MinConstraint.class::isInstance)
				.map(MinConstraint.class::cast)
				.findFirst()
				.get();
		
		return value -> {
			if(value == null) return FieldValidationResult.ok();
			
			boolean isValid = false;
			
			if(value instanceof Number numberValue) {
				isValid = isGreaterOrEqualThan(numberValue, min.getValue());
			}else if(value instanceof String str && str.matches(NUMERIC_REGEX)) {
				isValid = isGreaterOrEqualThan(new BigDecimal(str), min.getValue());
			}else {
				return FieldValidationResult.fail(
						new FieldValidationError(fieldName, "It was not possible to compare the value " + value)
						);
			}
			
			return isValid 
					? FieldValidationResult.ok()
					: FieldValidationResult.fail(
							new FieldValidationError(fieldName, "The %s value is less than %s".formatted(value, min.getValue()))
							);
		};
	}

	@Override
	public boolean supports(FieldConstraint constraint) {
		return constraint instanceof MinConstraint;
	}
	
	private static boolean isGreaterOrEqualThan(Number target, Number reference) {
		return toBigDecimal(target).compareTo(toBigDecimal(reference)) >=0;
	}

}
