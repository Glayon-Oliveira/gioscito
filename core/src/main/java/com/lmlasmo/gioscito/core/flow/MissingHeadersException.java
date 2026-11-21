package com.lmlasmo.gioscito.core.flow;

import java.util.Set;

import lombok.Getter;

@Getter
public class MissingHeadersException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	private Set<String> missingHeaders;
	
	public MissingHeadersException(String message, Set<String> missingHeaders) {
		super(message);
		this.missingHeaders = missingHeaders;
	}
	
}
