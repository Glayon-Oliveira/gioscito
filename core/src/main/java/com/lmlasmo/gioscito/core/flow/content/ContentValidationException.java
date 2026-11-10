package com.lmlasmo.gioscito.core.flow.content;

import java.util.Collection;
import java.util.Set;

import lombok.Getter;

@Getter
public class ContentValidationException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private Set<FieldValidationResult> failedResults;
	
	public ContentValidationException(Collection<FieldValidationResult> failedResults) {
		this.failedResults = Set.copyOf(failedResults);
	}
	
	public ContentValidationException(String message, Collection<FieldValidationResult> failedResults) {
		super(message);
		this.failedResults = Set.copyOf(failedResults);
	}
	
}
