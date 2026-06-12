package com.lmlasmo.gioscito.scheme.constraint.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.scheme.constraint.NotNullConstraint;

public class NotNullContentValidatorFactory implements ConstraintContentValidatorFactory {

	@Override
	public FieldConstraintContentValidator create(FieldScheme fieldScheme) {
		String name = fieldScheme.getName();
		
		return value -> {
			if(value == null) {
				return FieldValidationResult.fail(new FieldValidationError(name, "Value must be not null"));
			}
			
			return FieldValidationResult.ok();
		};
	}

	@Override
	public boolean supports(FieldConstraint constraint) {
		return constraint instanceof NotNullConstraint notnull && notnull.isActive();
	}
	
	@Override
	public Set<ContentInnerOption> innerOptions() {
		return Set.of(
				ContentInnerOption.ON_INNER,
				ContentInnerOption.ON_ARRAY,
				ContentInnerOption.ON_STRUCT
				);
	}

}
