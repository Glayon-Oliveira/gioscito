package com.lmlasmo.gioscito.core.content.model;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class FieldValidationError {
	
	@NonNull private String name;
	@NonNull private String message;
	
}
