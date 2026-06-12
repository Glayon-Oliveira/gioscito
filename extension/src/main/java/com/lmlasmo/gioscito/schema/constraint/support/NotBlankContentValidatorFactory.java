package com.lmlasmo.gioscito.schema.constraint.support;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.schema.constraint.NotBlankConstraint;

public class NotBlankContentValidatorFactory implements ConstraintContentValidatorFactory {

	@Override
	public FieldConstraintContentValidator create(FieldSchema fieldSchema) {
		String name = fieldSchema.getName();
		
		return value -> {
			if(value == null) return FieldValidationResult.ok();
			
			if(!value.toString().isBlank()) {
				return FieldValidationResult.ok();
			}
			
			return FieldValidationResult.fail(
					new FieldValidationError(name, "Value cannot be blank")
					);
		};
	}

	@Override
	public boolean supports(FieldConstraint constraint) {
		return constraint instanceof NotBlankConstraint notblank && notblank.isActive();
	}

}
