package com.lmlasmo.gioscito.core.flow.content.update;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

@Getter
@EqualsAndHashCode
public class AppendSetterElement implements SuperSetterElement{
	
	private PrimarySetterElement subElement;
	
	@Setter(AccessLevel.PACKAGE)
	private SetterElement parent;
	
	public AppendSetterElement(@NonNull PrimarySetterElement value) {
		this(value, null);
		
		SetterElement.setParent(value, this);
	}
	
	AppendSetterElement(@NonNull PrimarySetterElement value, SetterElement parent) {
		this.subElement = value;
		this.parent = parent;
		
		SetterElement.setParent(value, parent);
	}
	
}