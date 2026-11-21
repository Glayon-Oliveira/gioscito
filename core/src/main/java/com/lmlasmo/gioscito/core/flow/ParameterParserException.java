package com.lmlasmo.gioscito.core.flow;

import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.content.ContentParserException;
import com.lmlasmo.gioscito.core.flow.content.ParserError;

import lombok.NonNull;

public class ParameterParserException extends ContentParserException {
	
	private static final long serialVersionUID = 1L;
	
	public ParameterParserException(@NonNull Map<String, Set<ParserError>> fieldsErrors) {
		super(fieldsErrors);
	}

	public ParameterParserException(String message, @NonNull Map<String, Set<ParserError>> fieldsErrors) {
		super(message, fieldsErrors);
	}
	
}
