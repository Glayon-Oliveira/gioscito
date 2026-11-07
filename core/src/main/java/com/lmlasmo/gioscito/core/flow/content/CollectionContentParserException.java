package com.lmlasmo.gioscito.core.flow.content;

import java.util.Map;
import java.util.Set;

import lombok.Getter;
import lombok.NonNull;

public class CollectionContentParserException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	@Getter private Map<String, Set<ParserError>> fieldsErrors;
	
	public CollectionContentParserException(@NonNull Map<String, Set<ParserError>> fieldsErrors) {
		super("Collection parser failed");
		this.fieldsErrors = fieldsErrors;
	}
	
	public CollectionContentParserException(String message, @NonNull Map<String, Set<ParserError>> fieldsErrors) {
		super(message);
		this.fieldsErrors = fieldsErrors;
	}

}
