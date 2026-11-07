package com.lmlasmo.gioscito.core.flow.content;

import java.util.Collection;
import java.util.Set;

import lombok.Getter;

@Getter
public class CollectionContentValidationException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private Set<FieldValidationResult> failedResults;
	
	public CollectionContentValidationException(Collection<FieldValidationResult> failedResults) {
		this.failedResults = Set.copyOf(failedResults);
	}
	
	public CollectionContentValidationException(String message, Collection<FieldValidationResult> failedResults) {
		super(message);
		this.failedResults = Set.copyOf(failedResults);
	}
	
}
