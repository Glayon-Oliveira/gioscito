package com.lmlasmo.gioscito.core.flow.crud.content;

import java.util.Set;

import lombok.Getter;

public class UnknownFieldsException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	@Getter private Set<String> unknownFields;
	
	public UnknownFieldsException(Set<String> unknownFields) {
		super("There are unknown fields");
		this.unknownFields = unknownFields;
	}
	
	public UnknownFieldsException(String message, Set<String> unknownFields) {
		super(message);
		this.unknownFields = unknownFields;
	}

}
