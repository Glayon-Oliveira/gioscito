package com.lmlasmo.gioscito.core.schema.compiler.parser;

import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;

public class FieldConstraintParserResult<T extends FieldConstraint> extends ComponentParserResult<T> {
	
	public FieldConstraintParserResult(T value) {
		super(value);
	}

	public FieldConstraintParserResult(ComponentParserError error) {
		super(error);
	}
	
}
