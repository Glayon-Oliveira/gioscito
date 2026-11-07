package com.lmlasmo.gioscito.core.schema.compiler.parser;

import com.lmlasmo.gioscito.core.schema.FieldType;

public class FieldTypeParserResult<T extends FieldType> extends ComponentParserResult<T> {
	
	public FieldTypeParserResult(T value) {
		super(value);
	}

	public FieldTypeParserResult(ComponentParserError error) {
		super(error);
	}
	
}
