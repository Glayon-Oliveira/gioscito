package com.lmlasmo.gioscito.schema.property.support;

public class DeleteRestrictedException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	public DeleteRestrictedException(String message) {
		super(message);
	}

}
