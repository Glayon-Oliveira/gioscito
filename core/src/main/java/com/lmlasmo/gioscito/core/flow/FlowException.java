package com.lmlasmo.gioscito.core.flow;

import java.util.Set;

import lombok.Getter;

@Getter
public class FlowException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	private int httpStatus = 500;
	private Set<ErrorProperty> properties = Set.of();
	
	public FlowException(String message) {
		super(message);
	}
	
	public FlowException(String message, Throwable cause) {
		super(message, cause);
	}
	
	public FlowException(String message, Set<ErrorProperty> properties) {
		super(message);
		this.properties = properties;
	}
	
	public FlowException(String message, Throwable cause, Set<ErrorProperty> properties) {
		super(message, cause);
		this.properties = properties;
	}
	
	public FlowException(int httpStatus, String message) {
		super(message);
		verifyInterval(httpStatus);
		this.httpStatus = httpStatus;
	}
	
	public FlowException(int httpStatus, String message, Throwable cause) {
		super(message, cause);
		verifyInterval(httpStatus);
		this.httpStatus = httpStatus;
	}
	
	public FlowException(int httpStatus, String message, Set<ErrorProperty> properties) {
		super(message);
		verifyInterval(httpStatus);
		this.httpStatus = httpStatus;
		this.properties = properties;
	}
	
	public FlowException(int httpStatus, String message, Throwable cause, Set<ErrorProperty> properties) {
		super(message, cause);
		verifyInterval(httpStatus);
		this.httpStatus = httpStatus;
		this.properties = properties;
	}
	
	private void verifyInterval(int httpStatus) {
		if(Integer.toString(httpStatus).length() != 3) {
			throw new IllegalArgumentException("The HTTP status must be between 100 and 999.");
		}
	}

}
