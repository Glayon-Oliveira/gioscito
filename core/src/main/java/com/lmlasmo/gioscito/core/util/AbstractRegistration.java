package com.lmlasmo.gioscito.core.util;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

public abstract class AbstractRegistration implements Registration {
	
	@Getter(AccessLevel.PUBLIC)
	@Setter(AccessLevel.PROTECTED)
	@NonNull
	private Set<Class<?>> denyNull = Set.of();

	private Map<Class<?>, Object> storage = new HashMap<>();
	
	@Override
	public Registration add(Object entity) {
		if(!accept(entity.getClass())) {
			throw new IllegalArgumentException("The %s is not a required entity".formatted(entity.getClass()));
		}
		
		requires()
		.stream()
		.filter(c -> c.isInstance(entity))
		.forEach(c -> storage.put(c, entity));
		
		return this;
	}
	
	@Override
	public Set<Object> entities() {
		return Set.copyOf(storage.values());
	}
	
	@Override
	public boolean contains(Class<?> entity) {
		return storage.keySet()
				.stream()
				.anyMatch(c -> entity.isAssignableFrom(c));
	}
	
	@SuppressWarnings("unchecked")
	protected Set<Class<?>> merge(Set<Class<?>>... required) {
	    return Arrays.stream(required)
	        .flatMap(Set::stream)
	        .collect(Collectors.toUnmodifiableSet());
	}
	
	@SuppressWarnings("unchecked")
	protected <T> T get(Class<T> clazz) {
		T value = (T) storage.get(clazz);
		
		if(value == null) {
			boolean deny = denyNull.stream()
					.anyMatch(c -> c.isAssignableFrom(clazz));
			
			if(deny) {
				throw new IllegalStateException(
						"The required entities cannot be null: " + 
						denyNull.stream()
							.map(Object::toString)
							.collect(Collectors.joining(", "))
							);
			}
		}
		
		return value;
	}
	
	protected <T> void getAndExecute(Class<T> clazz, Consumer<T> exec) {
		T entity = get(clazz);
		
		if(entity != null) {
			exec.accept(entity);
		}
	}
	
	protected void clean() {
		storage.clear();
	}
	
}
