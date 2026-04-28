package com.lmlasmo.gioscito.core.schema.compiler.parser;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ComponentParserError {

	@NonNull private String name;
	@NonNull private String message;
	
	private ComponentParserError error;
	
	public ComponentParserError(String name, String message, @NonNull ComponentParserError error) {
		this(name, message);
		this.error = error;
	}
	
}
