package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.List;

import lombok.Getter;

@Getter
public class DataValidationException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private List<FieldDataValidationError> errors;
	
	public DataValidationException(String message, List<FieldDataValidationError> errors) {
		super(message);
		this.errors = errors;
	}
	
}
