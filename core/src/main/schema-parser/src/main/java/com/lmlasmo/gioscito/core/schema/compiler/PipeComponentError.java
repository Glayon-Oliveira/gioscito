package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@AllArgsConstructor
public class PipeComponentError {

	@NonNull private String name;
	@NonNull private String message;
	
	private Set<PipeComponentError> errors;
	
	public PipeComponentError(String name, String message, PipeComponentError error) {
		this(name, message, Set.of(error));
	}
	
}
