package com.lmlasmo.gioscito.core.util;

import java.util.Set;

public interface Registration {
	
	Set<Class<?>> requires();
	
	Registration add(Object entity);
	
	Set<Object> entities();
	
	boolean contains(Class<?> entity);
	
	default boolean contains(Object entity) {
		return contains(entity.getClass());
	}

	void register();
	
	default boolean accept(Class<?> entity) {
		return requires().stream()
				.anyMatch(r -> r.isAssignableFrom(entity));
	}
	
}
