package com.lmlasmo.gioscito.scheme.constraint.support;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.scheme.constraint.NotBlankConstraint;

public class NotBlankContentValidatorFactory implements ConstraintContentValidatorFactory {

	@Override
	public FieldConstraintContentValidator create(FieldScheme fieldScheme) {
		String name = fieldScheme.getName();
		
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
