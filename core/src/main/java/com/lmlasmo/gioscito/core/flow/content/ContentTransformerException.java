package com.lmlasmo.gioscito.core.flow.content;

public class ContentTransformerException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	public ContentTransformerException(String message) {
		super(message);
	}
	
	public ContentTransformerException(String message, Throwable cause) {
		super(message, cause);
	}

}
