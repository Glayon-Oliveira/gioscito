package com.lmlasmo.gioscito.core.flow.data.validation;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class FieldDataValidationError {

	@NonNull private String name;
	@NonNull private String message;
	
}
