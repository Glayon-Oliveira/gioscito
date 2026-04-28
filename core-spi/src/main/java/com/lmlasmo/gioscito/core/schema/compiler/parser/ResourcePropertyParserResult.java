package com.lmlasmo.gioscito.core.schema.compiler.parser;

import com.lmlasmo.gioscito.core.schema.model.ResourceProperty;

public class ResourcePropertyParserResult<T extends ResourceProperty> extends ComponentParserResult<T> {
	
	public ResourcePropertyParserResult(ComponentParserError error) {
		super(error);
	}

	public ResourcePropertyParserResult(T value) {
		super(value);
	}	

}
