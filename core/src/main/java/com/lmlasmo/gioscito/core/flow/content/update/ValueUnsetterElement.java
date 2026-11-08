package com.lmlasmo.gioscito.core.flow.content.update;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
public class ValueUnsetterElement implements PrimaryUnsetterElement, SimpleUpdateElement<UnsetterElement> {
	
	@Setter
	private boolean unset = true;
	
	@Setter(value = AccessLevel.PACKAGE)
	private UnsetterElement parent;
	
	public ValueUnsetterElement(boolean unset) {
		this.unset = unset;
	}
	
	ValueUnsetterElement(boolean value, UnsetterElement parent) {
		this(value);
		this.parent = parent;
	}
	
}