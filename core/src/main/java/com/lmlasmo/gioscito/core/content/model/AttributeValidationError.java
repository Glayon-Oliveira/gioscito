package com.lmlasmo.gioscito.core.content.model;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AttributeValidationError {

	@NonNull private String name;
	@NonNull private String message;
	
}
