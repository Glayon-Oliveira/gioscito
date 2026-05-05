package com.lmlasmo.gioscito.core.scheme.compiler.parser;

import com.lmlasmo.gioscito.core.scheme.model.ResourceProperty;

public class ResourcePropertyParserResult<T extends ResourceProperty> extends ComponentParserResult<T> {
	
	public ResourcePropertyParserResult(ComponentParserError error) {
		super(error);
	}

	public ResourcePropertyParserResult(T value) {
		super(value);
	}	

}
