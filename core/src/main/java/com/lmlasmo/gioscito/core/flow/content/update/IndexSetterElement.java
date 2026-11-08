package com.lmlasmo.gioscito.core.flow.content.update;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

@Getter
@EqualsAndHashCode
public class IndexSetterElement implements SuperSetterElement {
	
	private final int index;
	
	@NonNull private PrimarySetterElement subElement;
	
	@Setter(AccessLevel.PACKAGE)
	private SetterElement parent;
	
	public IndexSetterElement(int index, PrimarySetterElement value) {
		this(index, value, null);
		
		SetterElement.setParent(value, this);
	}
	
	IndexSetterElement(int index, @NonNull PrimarySetterElement value, SetterElement parent) {
		this.index = index;
		this.subElement = value;
		this.parent = parent;
		
		SetterElement.setParent(value, parent);
	}
	
}