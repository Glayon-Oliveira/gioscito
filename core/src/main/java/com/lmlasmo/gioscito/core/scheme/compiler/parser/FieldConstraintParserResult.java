package com.lmlasmo.gioscito.core.scheme.compiler.parser;

import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;

public class FieldConstraintParserResult<T extends FieldConstraint> extends ComponentParserResult<T> {
	
	public FieldConstraintParserResult(T value) {
		super(value);
	}

	public FieldConstraintParserResult(ComponentParserError error) {
		super(error);
	}
	
}
