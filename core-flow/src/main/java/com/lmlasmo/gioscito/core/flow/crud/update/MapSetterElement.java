package com.lmlasmo.gioscito.core.flow.crud.update;

import java.util.LinkedHashMap;
import java.util.Map;

import lombok.NoArgsConstructor;
import lombok.NonNull;

@NoArgsConstructor
public class MapSetterElement extends MapUpdateElement<SetterElement> implements PrimarySetterElement {
	
	public MapSetterElement(@NonNull Map<String, SetterElement> map) {
		super(normalizeMap(map, null));
	}
	
	MapSetterElement(@NonNull Map<String, SetterElement> map, SetterElement parent) {
		super(normalizeMap(map, null), parent);
	}
	
	@Override
	protected <T extends UpdateElement<?>> SetterElement normalize(SetterElement element, T parent) {
		return MapSetterElement.normalizeElement(element, (SetterElement) parent);
	}
	
	private static Map<String, SetterElement> normalizeMap(Map<String, SetterElement> map, SetterElement parent) {
		Map<String, SetterElement> result = new LinkedHashMap<>();
		
		for(Entry<String, SetterElement> ey: map.entrySet()) {
			SetterElement element = ey.getValue();
			SetterElement normalized = normalizeElement(element, parent);
			
			if(normalized != null) {
				result.put(ey.getKey(), normalized);
			}
		}
		
		return result;
	}
	
	private static SetterElement normalizeElement(SetterElement value, SetterElement parent) {
		SetterElement current = value;
		
		SetterElement currentParent = parent;
		
		for(;currentParent != null; currentParent = currentParent.getParent()) {
			if(currentParent instanceof ArraySetterElement
				|| currentParent instanceof AppendSetterElement) {
				
				break;
			}
		}

		boolean isArray = currentParent instanceof ArraySetterElement;
		boolean isAppend = currentParent instanceof AppendSetterElement;
		
		if(current instanceof AppendSetterElement appendSetter) {
			if(isArray || isAppend) {
				return null;
			}
			
			SetterElement valueElement = normalizeElement(appendSetter.getSubElement(), appendSetter);
			
			if(valueElement == null) {
				return null;
			}else if(!valueElement.equals(appendSetter.getSubElement())) {
				current = new AppendSetterElement(
						(PrimarySetterElement) valueElement,
						appendSetter.getParent()
						);
			}
		}else if(current instanceof IndexSetterElement indexSetter) {
			if(isArray || isAppend) {
				return null;
			}
			
			SetterElement valueElement = normalizeElement(indexSetter.getSubElement(), indexSetter);
			
			if(valueElement == null) {
				return null;
			}else if(!valueElement.equals(indexSetter.getSubElement())) {
				current = new IndexSetterElement(
						indexSetter.getIndex(),
						(PrimarySetterElement) valueElement,
						indexSetter.getParent()
						);
			}
		}
		
		return current;
	}
	
}