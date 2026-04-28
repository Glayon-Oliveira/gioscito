package com.lmlasmo.gioscito.core.schema.compiler.parser;

import com.lmlasmo.gioscito.core.schema.model.FieldProperty;

public class FieldPropertyParserResult<T extends FieldProperty> extends ComponentParserResult<T> {

	public FieldPropertyParserResult(ComponentParserError error) {
		super(error);
	}
	
	public FieldPropertyParserResult(T value) {
		super(value);
	}
	
}
