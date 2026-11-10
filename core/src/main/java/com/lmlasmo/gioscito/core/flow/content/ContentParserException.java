package com.lmlasmo.gioscito.core.flow.content;

import java.util.Map;
import java.util.Set;

import lombok.Getter;
import lombok.NonNull;

public class ContentParserException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	@Getter private Map<String, Set<ParserError>> fieldsErrors;
	
	public ContentParserException(@NonNull Map<String, Set<ParserError>> fieldsErrors) {
		super("Collection parser failed");
		this.fieldsErrors = fieldsErrors;
	}
	
	public ContentParserException(String message, @NonNull Map<String, Set<ParserError>> fieldsErrors) {
		super(message);
		this.fieldsErrors = fieldsErrors;
	}

}
