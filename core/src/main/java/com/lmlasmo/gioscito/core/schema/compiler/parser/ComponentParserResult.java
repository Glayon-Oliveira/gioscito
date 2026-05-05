package com.lmlasmo.gioscito.core.schema.compiler.parser;

import lombok.Getter;
import lombok.NonNull;

@Getter
public abstract class ComponentParserResult<T> {

	private T value;
	private ComponentParserError error;
	
	public ComponentParserResult(@NonNull T value) {
		this.value = value;
	}
	
	public ComponentParserResult(@NonNull ComponentParserError error) {
		this.error = error;
	}
	
	public boolean isSuccessful() {
		return error == null;
	}
	
	public boolean isFailure() {
		return !isSuccessful();
	}
	
}
