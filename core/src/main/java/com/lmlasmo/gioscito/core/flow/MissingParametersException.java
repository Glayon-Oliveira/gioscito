package com.lmlasmo.gioscito.core.flow;

import java.util.Set;

import lombok.Getter;

@Getter
public class MissingParametersException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	private Set<String> missingParams;
	
	public MissingParametersException(String message, Set<String> missingParams) {
		super(message);
		this.missingParams = missingParams;
	}

}
