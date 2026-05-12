package com.lmlasmo.gioscito.core.util;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class CloseableRegistry {

	private boolean closed = false;
	
	public void close() {
		if(closed) throw new UnsupportedOperationException("This registry already is closed");
		
		this.closed = true;
	}
	
	@SuppressWarnings("unchecked")
	protected <T> void add(@NonNull T entity, @NonNull LinkedHashSet<T> source) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		remove((Class<T>) entity.getClass(), source);
		source.add(entity);
	}
	
	protected <T> void addBefore(@NonNull T entity, @NonNull Class<? extends T> target, @NonNull LinkedHashSet<T> source) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		Set<T> entities = insertBeforeOrAfterType(entity, target, source, true);
		
		source.clear();
		source.addAll(entities);
	}
	
	protected <T> void addAfter(@NonNull T entity, @NonNull Class<? extends T> target, @NonNull LinkedHashSet<T> source) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		Set<T> entities = insertBeforeOrAfterType(entity, target, source, false);
		
		source.clear();
		source.addAll(entities);
	}
	
	protected <T> void remove(@NonNull Class<T> clazz, @NonNull LinkedHashSet<T> source) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		source.removeIf(t -> t.getClass().equals(clazz));
	}
	
	private <T> Set<T> insertBeforeOrAfterType(@NonNull T entity, @NonNull Class<? extends T> target, 
			@NonNull LinkedHashSet<T> source, boolean insertBefore) {
		
		Set<T> entities = new LinkedHashSet<>();
		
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
		
		return entities;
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
