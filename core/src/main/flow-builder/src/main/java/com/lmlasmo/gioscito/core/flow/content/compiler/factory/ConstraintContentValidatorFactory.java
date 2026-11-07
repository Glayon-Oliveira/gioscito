package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import com.lmlasmo.gioscito.core.flow.content.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.schema.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.FieldSchema;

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
