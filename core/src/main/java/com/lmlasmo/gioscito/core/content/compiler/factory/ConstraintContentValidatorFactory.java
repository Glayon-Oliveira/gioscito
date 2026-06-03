package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;

public interface ConstraintContentValidatorFactory extends FieldContentFactory<FieldConstraintContentValidator>,
	NestedContentSupport {

	public boolean supports(FieldConstraint constraint);
	
	@Override
	default boolean supports(FieldSchema fieldSchema) {
		return fieldSchema.getConstraints()
				.stream()
				.anyMatch(this::supports);
	}
	
}
