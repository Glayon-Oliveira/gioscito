package com.lmlasmo.gioscito.core.flow.crud.update;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@SuppressWarnings("rawtypes")
@NoArgsConstructor
public abstract class MapUpdateElement<V extends UpdateElement<?>> implements UpdateElement<V>, Map<String, V> {
	
	@Getter
	private V parent;
	
	private Map<String, V> map = new LinkedHashMap<>();
	
	MapUpdateElement(@NonNull Map<String, V> map) {
		for(Object value: map.values()) {
			Objects.requireNonNull(value);
		}
		
		this.map = map;
		
		insertSelfParent();
	}
	
	MapUpdateElement(@NonNull Map<String, V> map, V parent) {
		this(map);
		this.parent = parent;
		
		insertSelfParent();
	}
	
	void setParent(V parent) {
		this.parent = parent;
		
		map = normalize(map, this);
	}
	
	@Override
	public int size() {
		return map.size();
	}

	@Override
	public boolean isEmpty() {
		return map.isEmpty();
	}

	@Override
	public boolean containsKey(@NonNull Object key) {
		return map.containsKey(key);
	}

	@Override
	public boolean containsValue(Object value) {
		return map.containsValue(value);
	}

	@Override
	public V get(@NonNull Object key) {
		return map.get(key);
	}

	@Override
	public V put(@NonNull String key, @NonNull V value) {
		value = Objects.requireNonNull(normalize(value, this));
		
		UpdateElement.setParent(value, this);
		
		V old = map.put(key, value);
		
		if(old != null && !old.equals(value)) {
			UpdateElement.removeParent(old);
		}
		
		return old;
	}

	@Override
	public V remove(@NonNull Object key) {
		V element = map.remove(key);
		
		UpdateElement.removeParent(element);
		
		return element;
	}
	

	@Override
	public void putAll(Map<? extends String, ? extends V> m) {
		for(Entry<? extends String, ? extends V> ey: m.entrySet()) {
			String key = ey.getKey();
			V value = Objects.requireNonNull(normalize(
					Objects.requireNonNull(ey.getValue()),
					this
					));
			
			put(key, value);
		}
	}
	
	@Override
	public void clear() {
		map.clear();
	}

	@Override
	public Set<String> keySet() {
		return map.keySet();
	}

	@Override
	public Collection<V> values() {
		return map.values();
	}

	@Override
	public Set<Entry<String, V>> entrySet() {
		return map.entrySet();
	}
	
	protected void insertSelfParent() {
		this.values()
		.forEach(this::insertSelfParent);
	}
	
	private void insertSelfParent(UpdateElement element) {
		UpdateElement.setParent(element, this);
	}
	
	private <T extends UpdateElement<?>> Map<String, V> normalize(Map<String, V> map, T parent) {
		Map<String, V> result = new LinkedHashMap<>();
		
		for(Entry<String, V> ey: map.entrySet()) {
			V element = ey.getValue();
			V normalized = normalize(element, parent);
			
			if(normalized != null) {
				result.put(ey.getKey(), normalized);
			}
		}
		
		return result;
	}
	
	protected abstract <T extends UpdateElement<?>> V normalize(V element, T parent);
	
}