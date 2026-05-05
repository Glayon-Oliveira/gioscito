package com.lmlasmo.gioscito.core.scheme.compiler.postprocess;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ComponentValidationError {

	@NonNull private String name;
	@NonNull private String message;
	
	private ComponentValidationError error;
	
	public ComponentValidationError(String name, String message, @NonNull ComponentValidationError error) {
		this(name, message);
		this.error = error;
	}
	
}
