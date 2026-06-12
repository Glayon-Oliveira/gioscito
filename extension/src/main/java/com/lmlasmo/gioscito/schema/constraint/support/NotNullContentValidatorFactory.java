package com.lmlasmo.gioscito.schema.constraint.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.schema.constraint.NotNullConstraint;

public class NotNullContentValidatorFactory implements ConstraintContentValidatorFactory {

	@Override
	public FieldConstraintContentValidator create(FieldSchema fieldSchema) {
		String name = fieldSchema.getName();
		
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
	public Set<NestedContentOption> nestedOptions() {
		return Set.of(
				NestedContentOption.ON_NESTED,
				NestedContentOption.ON_ARRAY,
				NestedContentOption.ON_STRUCT
				);
	}

}
