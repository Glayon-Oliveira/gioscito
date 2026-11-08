package com.lmlasmo.gioscito.core.flow.content.update;

import java.util.Map;

import lombok.NoArgsConstructor;
import lombok.NonNull;

@NoArgsConstructor
public class MapSetterElement extends MapUpdateElement<SetterElement> implements PrimarySetterElement {
	
	public MapSetterElement(@NonNull Map<String, SetterElement> map) {
		super(map);
	}
	
	MapSetterElement(@NonNull Map<String, SetterElement> map, SetterElement parent) {
		super(map, parent);
	}
	
	protected <T extends SetterElement> void verify(SetterElement element, T parent) {
		if(!hasArrayParent((SetterElement) parent)) {
			return;
		}
		
		if(element instanceof MapSetterElement mapSetter) {
			mapSetter.values().forEach(v -> verify(v, parent));
		}
		
		if(element instanceof SuperSetterElement) {
			throw new NestedArrayOperationException("Array 'append' and 'index' operations cannot be nested inside another array operation");
		}
	}
	
	private boolean hasArrayParent(SetterElement element) {
		SetterElement current = element;
		
		while(current != null) {
			if(current instanceof SuperSetterElement || current instanceof ArraySetterElement) {
				return true;
			}else {
				current = current.getParent();
			}
		}
		
		return false;
	}
	
}