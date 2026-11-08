package com.lmlasmo.gioscito.core.flow.content.update;

import java.util.Collection;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
public class ValueSetterElement<T> implements PrimarySetterElement, SimpleUpdateElement<SetterElement> {
	
	@Setter
	private T value;
	
	@Setter(value = AccessLevel.PACKAGE)
	private SetterElement parent;
	
	public ValueSetterElement(T value) {
		this.value = value;
	}
	
	ValueSetterElement(T value, SetterElement parent) {
		this(value);
		this.parent = parent;
	}
	public boolean isNull() {
		return getValue() == null;
	}
	
	public boolean isNotNull() {
		return !isNull();
	}
	
	public boolean isArray() {
		return getValue() instanceof Collection<?>;
	}
	
}