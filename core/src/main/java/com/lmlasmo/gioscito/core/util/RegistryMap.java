package com.lmlasmo.gioscito.core.util;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class RegistryMap<K, T> implements Map<K, T> {
	
	@NonNull private Map<K, T> map;
	
	public RegistryMap(@NonNull Collection<T> values, @NonNull Function<T, K> extractKey) {
		this.map = values.stream()
				.collect(Collectors.toMap(extractKey, v -> v));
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
	public boolean containsKey(Object key) {
		return map.containsKey(key);
	}

	@Override
	public boolean containsValue(Object value) {
		return map.containsValue(value);
	}

	@Override
	public T get(Object key) {
		return map.get(key);
	}

	@Override
	public Set<K> keySet() {
		return map.keySet();
	}

	@Override
	public Collection<T> values() {
		return map.values();
	}

	@Override
	public Set<Entry<K, T>> entrySet() {
		return map.entrySet();
	}

	@Override
	public T put(K key, T value) {throw new UnsupportedOperationException();}

	@Override
	public T remove(Object key) {throw new UnsupportedOperationException();}

	@Override
	public void putAll(Map<? extends K, ? extends T> m) {throw new UnsupportedOperationException();}

	@Override
	public void clear() {throw new UnsupportedOperationException();}
	
}
