package com.lmlasmo.gioscito.core.util;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class CloseableRegistry {

	private boolean closed = false;
	
	private Map<Class<?>, LinkedHashSet<? extends Object>> registries = new HashMap<>();
	
	public void close() {
		if(closed) throw new UnsupportedOperationException("This registry already is closed");
		
		this.closed = true;
	}
	
	@SuppressWarnings("unchecked")
	protected <T> Set<T> get(Class<T> type) {
		if(!registries.containsKey(type)) {
			registries.put(type, new LinkedHashSet<>());
		}
		
		LinkedHashSet<T> source = (LinkedHashSet<T>) registries.get(type);
		
		return Collections.unmodifiableSet(source);
	}
	
	@SuppressWarnings("unchecked")
	protected <T extends U, U> void add(@NonNull T entity, Class<U> type) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		if(!registries.containsKey(type)) {
			registries.put(type, new LinkedHashSet<>());
		}
		
		LinkedHashSet<T> source = (LinkedHashSet<T>) registries.get(type);
		
		remove((Class<T>) entity.getClass(), type);
		source.add(entity);
	}
	
	protected <T extends U, U> void addBefore(@NonNull T entity, @NonNull Class<? extends U> target, Class<U> type) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		insertBeforeOrAfterType(entity, target, type, true);
	}
	
	protected <T extends U, U> void addAfter(@NonNull T entity, @NonNull Class<? extends U> target, Class<U> type) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		insertBeforeOrAfterType(entity, target, type, false);
	}
	
	@SuppressWarnings("unchecked")
	protected <T extends U, U> void remove(@NonNull Class<T> clazz, Class<U> type) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		LinkedHashSet<T> source = (LinkedHashSet<T>) registries.get(type);
		
		if(source == null) return;
		
		source.removeIf(t -> t.getClass().equals(clazz));
	}
	
	@SuppressWarnings("unchecked")
	private <T extends U, U> void insertBeforeOrAfterType(@NonNull T entity, @NonNull Class<? extends U> target, Class<U> type, boolean insertBefore) {
		Set<T> entities = new LinkedHashSet<>();
		
		LinkedHashSet<T> source = (LinkedHashSet<T>) registries.get(type);
		
		if(source == null) return;
		
		for(T fac: source) {
			if(fac.getClass().equals(entity.getClass())) {
				continue;
			}
			
			if(!insertBefore) entities.add(fac);
			
			if(target.isInstance(fac)) {
				entities.add(entity);
			}
			
			if(insertBefore) {
				entities.add(fac);
			}
		}
		
		if(!entities.contains(entity)) {
			entities.add(entity);
		}
		
		source.clear();
		source.addAll(entities);
	}
	
	public static <C extends CloseableRegistry> void closeAllIfOpen(Collection<C> registries) {
		registries.stream()
		.filter(cr -> !cr.isClosed())
		.forEach(CloseableRegistry::close);
	}
	
	@SafeVarargs
	public static <C extends CloseableRegistry> void closeAllIfOpen(C... registries) {
		closeAllIfOpen(List.of(registries));
	}
	
}
