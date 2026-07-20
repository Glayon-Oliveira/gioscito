package com.lmlasmo.gioscito.scheme.property;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ReadonlyProperty extends RequiredProperty {

	private final String name = "readonly";

	@NonNull private OnUpdateOperation operation;
	
	public static enum OnUpdateOperation {
		PRESERVE,
		ENSURE,
	}
	
}
