package com.lmlasmo.gioscito.core.flow.publisher;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@AllArgsConstructor
@NoArgsConstructor
public class ReactiveContext implements Map<String, Object> {

	@NonNull
	private Map<String, Object> map = new HashMap<>();

	@Override
	public int size() {
		return map.size();
	}

	@Override
	public boolean isEmpty() {
		return map.isEmpty();
	}

	@Override
	public boolean containsKey(Object key) {
		return map.containsKey(key);
	}

	@Override
	public boolean containsValue(Object value) {
		return map.containsValue(value);
	}

	@Override
	public Object get(Object key) {
		return map.get(key);
	}

	@Override
	public Object put(String key, Object value) {
		return map.put(key, value);
	}

	@Override
	public Object remove(Object key) {
		return map.remove(key);
	}

	@Override
	public void putAll(Map<? extends String, ? extends Object> m) {
		map.putAll(m);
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
	public Collection<Object> values() {
		return map.values();
	}

	@Override
	public Set<Entry<String, Object>> entrySet() {
		return map.entrySet();
	}
	
	public static class UnmodifiableReactiveContext extends ReactiveContext {
		
		public UnmodifiableReactiveContext(Map<String, Object> map) {
			super(map);
		}
		
		@Override
		public Object put(String key, Object value) {
			throw new UnsupportedOperationException("The context is unmodifiable");
		}

		@Override
		public Object remove(Object key) {
			throw new UnsupportedOperationException("The context is unmodifiable");
		}

		@Override
		public void putAll(Map<? extends String, ? extends Object> m) {
			throw new UnsupportedOperationException("The context is unmodifiable");
		}

		@Override
		public void clear() {
			throw new UnsupportedOperationException("The context is unmodifiable");
		}
		
	}
	
}
