package com.lmlasmo.gioscito.scheme.type.support;

public class CollectionReferenceCycleException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public CollectionReferenceCycleException(String message) {
		super(message);
	}
	
}
