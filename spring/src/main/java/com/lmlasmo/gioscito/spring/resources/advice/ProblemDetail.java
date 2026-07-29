package com.lmlasmo.gioscito.spring.resources.advice;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpStatus;

public class ProblemDetail extends org.springframework.http.ProblemDetail {

	private static final long serialVersionUID = 1L;
	
	public ProblemDetail(HttpStatus status) {
		setStatus(status);
		setProperty("timestamp", Instant.now());
	}
	
	public ProblemDetail(HttpStatus status, String detail) {
		this(status);
		setDetail(detail);
	}
	
	public ProblemDetail(HttpStatus status, String detail, Map<String, Object> properties) {
		this(status, detail);
		setProperties(properties);
	}
	
}
