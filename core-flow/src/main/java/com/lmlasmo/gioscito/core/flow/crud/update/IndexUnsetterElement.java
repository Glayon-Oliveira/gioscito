package com.lmlasmo.gioscito.core.flow.crud.update;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

@Getter
@EqualsAndHashCode
public class IndexUnsetterElement implements SuperUnsetterElement {
	
	private int index;
	
	@NonNull private PrimaryUnsetterElement subElement;
	
	@Setter(value = AccessLevel.PACKAGE)
	private UnsetterElement parent;
	
	public IndexUnsetterElement(int index, @NonNull PrimaryUnsetterElement value) {
		this.index = index;
		this.subElement = value;
		
		UnsetterElement.setParent(value, this);
	}
	
	public IndexUnsetterElement(int index, PrimaryUnsetterElement value, UnsetterElement parent) {
		this(index, value);
		this.parent = parent;
	}
	
}