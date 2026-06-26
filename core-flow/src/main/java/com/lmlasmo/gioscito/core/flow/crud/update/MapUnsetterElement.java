package com.lmlasmo.gioscito.core.flow.crud.update;

import java.util.LinkedHashMap;
import java.util.Map;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;

@Getter
@NoArgsConstructor
public class MapUnsetterElement extends MapUpdateElement<UnsetterElement> implements PrimaryUnsetterElement {
	
	private Map<String, UnsetterElement> map = new LinkedHashMap<>();
	
	@Setter(value = AccessLevel.PACKAGE)
	private UnsetterElement parent;

	public MapUnsetterElement(@NonNull Map<String, UnsetterElement> map) {
		this.putAll(map);
		
		if(this.containsValue(null)) {
			throw new NullPointerException("The map contains null value");
		}
		
		this.insertSelfParent();
	}
	
	public MapUnsetterElement(Map<String, UnsetterElement> value, UnsetterElement parent) {
		this(value);
		this.parent = parent;
	}
	
	protected <T extends UpdateElement<?>> UnsetterElement normalize(UnsetterElement element, T parent) {
		return element;
	};
	
}