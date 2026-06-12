package com.lmlasmo.gioscito.scheme.constraint.support;

import java.time.Instant;
import java.time.temporal.Temporal;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.scheme.constraint.FutureConstraint;
import com.lmlasmo.gioscito.scheme.util.ExtractHelper;

public class FutureContentValidatorFactory implements ConstraintContentValidatorFactory {

	@Override
	public FieldConstraintContentValidator create(FieldScheme fieldScheme) {
		String fieldName = fieldScheme.getName();
		FutureConstraint future = ExtractHelper.extractConstraint(fieldScheme, FutureConstraint.class)
				.get();
		
		Temporal temporal = future.getValue(); 
		
		return value -> {
			if(value == null) return FieldValidationResult.ok();
			
			boolean isFuture = true;
			
			if(value instanceof Temporal temp) {
				Instant instantValue = TemporalConstraintHelper.normalizeToInstant(temp);
				Instant reference = TemporalConstraintHelper.normalizeToInstant(temporal); 
				
				isFuture = isAfter(instantValue, reference);
			}
			
			if(isFuture) {
				return FieldValidationResult.ok();
			}else {
				FieldValidationError error = new FieldValidationError(
						fieldName,
						"The value must be in the future"
						);
				
				return FieldValidationResult.fail(error);
			}
		};
	}

	@Override
	public boolean supports(FieldConstraint constraint) {
		return constraint instanceof FutureConstraint;
	}
	
	private boolean isAfter(Instant timestamp, Instant reference) {
		return timestamp.isAfter(reference);
	}

}
