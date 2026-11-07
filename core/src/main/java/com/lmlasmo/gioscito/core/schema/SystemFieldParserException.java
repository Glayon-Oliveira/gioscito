package com.lmlasmo.gioscito.core.schema;

import lombok.Getter;

public class SystemFieldParserException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	@Getter private String field;
	
	public SystemFieldParserException(String field, String message) {
		super(message);
		this.field = field;
	}
	
}
