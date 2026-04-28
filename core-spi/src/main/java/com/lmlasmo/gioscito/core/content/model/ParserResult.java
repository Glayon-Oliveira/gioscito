package com.lmlasmo.gioscito.core.content.model;

import java.util.Collection;
import java.util.Set;

import lombok.Getter;

@Getter
public class ParserResult {

	private Object value;
	
	private Set<ParserError> errors;
	
	public ParserResult(Object value) {
		this.value = value;
	}
	
	public ParserResult(Collection<ParserError> errors) {
		this.errors = Set.copyOf(errors);
	}
	
	public static ParserResult ok(Object value) {
		return new ParserResult(value);
	}
	
	public static ParserResult fail(ParserError error) {
		return fail(Set.of(error));
	}
	
	public static ParserResult fail(Collection<ParserError> errors) {
		return new ParserResult(errors);
	}
	
	public boolean isSucessful() {
		return errors == null || (errors.isEmpty() && value != null);
	}
	
}
