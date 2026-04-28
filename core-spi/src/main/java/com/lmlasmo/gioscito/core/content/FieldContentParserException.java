package com.lmlasmo.gioscito.core.content;

import lombok.Getter;

@Getter
public class FieldContentParserException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	private String fieldName;
	
	public FieldContentParserException(String fieldName, String message) {
		super(message);
		this.fieldName = fieldName;
	}
	
	public FieldContentParserException(String fieldName, String message, Throwable cause) {
		super(message, cause);
		this.fieldName = fieldName;
	}

}
