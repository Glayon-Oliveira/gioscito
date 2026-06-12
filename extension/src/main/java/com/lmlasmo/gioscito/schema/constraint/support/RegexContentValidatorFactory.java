package com.lmlasmo.gioscito.schema.constraint.support;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.schema.constraint.RegexConstraint;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;

public class RegexContentValidatorFactory implements ConstraintContentValidatorFactory {
	
	@Override
	public FieldConstraintContentValidator create(FieldSchema fieldSchema) {
		String fieldName = fieldSchema.getName();
		
		RegexConstraint regex = ExtractHelper.extractConstraint(fieldSchema, RegexConstraint.class)
				.get();
		
		String message = (regex.getMessage() != null)
				? regex.getMessage()
				: "Value does not match the required pattern";
		
		return value -> {
			if(value == null) return FieldValidationResult.ok();
			
			if(regex.getPattern().matcher(value.toString()).matches()) {
				return FieldValidationResult.ok();
			}
			
			FieldValidationError error = new FieldValidationError(fieldName, message);
			
			return FieldValidationResult.fail(error);
		};
	}

	@Override
	public boolean supports(FieldConstraint constraint) {
		return constraint instanceof RegexConstraint;
	}

}
