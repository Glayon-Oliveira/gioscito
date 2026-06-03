package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

public interface ConstraintContentValidatorFactory extends FieldContentFactory<FieldConstraintContentValidator>,
	ContentInnerSupport {

	public boolean supports(FieldConstraint constraint);
	
	@Override
	default boolean supports(FieldScheme fieldScheme) {
		return fieldScheme.getConstraints()
				.stream()
				.anyMatch(this::supports);
	}
	
}
