package com.lmlasmo.gioscito.scheme.constraint.support;

import java.time.Instant;
import java.time.temporal.Temporal;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.scheme.constraint.PastConstraint;
import com.lmlasmo.gioscito.scheme.util.ExtractHelper;

public class PastContentValidatorFactory implements ConstraintContentValidatorFactory {
	
	@Override
	public FieldConstraintContentValidator create(FieldScheme fieldScheme) {
		String fieldName = fieldScheme.getName();
		
		PastConstraint past = ExtractHelper.extractConstraint(fieldScheme, PastConstraint.class)
				.get();
		
		Temporal temporal = past.getValue();
		
		return value -> {
			if(value == null) return FieldValidationResult.ok();
			
			boolean isPast = true;
			
			if(value instanceof Temporal temp) {
				Instant timestamp = TemporalConstraintHelper.normalizeToInstant(temp);
				Instant reference = TemporalConstraintHelper.normalizeToInstant(temporal);
				
				isPast = isBefore(timestamp, reference);
			}
			
			if(isPast) {
				return FieldValidationResult.ok();
			}else {
				FieldValidationError error = new FieldValidationError(
						fieldName,
						"The value must be a past date time"
						);
				
				return FieldValidationResult.fail(error);
			}
		};
	}
	
	@Override
	public boolean supports(FieldConstraint constraint) {
		return constraint instanceof PastConstraint;
	}
	
	private boolean isBefore(Instant timestamp, Instant reference) {
		return timestamp.isBefore(reference);
	}

}
