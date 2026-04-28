package com.lmlasmo.gioscito.core.scheme.compiler.parser;

import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;

public class FieldPropertyParserResult<T extends FieldProperty> extends ComponentParserResult<T> {

	public FieldPropertyParserResult(ComponentParserError error) {
		super(error);
	}
	
	public FieldPropertyParserResult(T value) {
		super(value);
	}
	
}
