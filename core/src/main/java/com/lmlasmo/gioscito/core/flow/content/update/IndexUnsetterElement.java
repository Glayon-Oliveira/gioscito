package com.lmlasmo.gioscito.core.flow.content.update;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

@Getter
@EqualsAndHashCode
public class IndexUnsetterElement implements SuperUnsetterElement {
	
	private int index;
	
	@NonNull private ValueUnsetterElement subElement;
	
	@Setter(value = AccessLevel.PACKAGE)
	private UnsetterElement parent;
	
	public IndexUnsetterElement(int index, @NonNull ValueUnsetterElement value) {
		this.index = index;
		this.subElement = value;
		
		UnsetterElement.setParent(value, this);
	}
	
	public IndexUnsetterElement(int index, ValueUnsetterElement value, UnsetterElement parent) {
		this(index, value);
		this.parent = parent;
	}
	
}