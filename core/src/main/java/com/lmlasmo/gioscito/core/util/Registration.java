package com.lmlasmo.gioscito.core.util;

import java.util.Set;

public interface Registration {
	
	Set<Class<?>> requires();
	
	Registration add(Object entity);

	void register();
	
	default boolean accept(Class<?> entity) {
		return requires().stream()
				.anyMatch(r -> r.isAssignableFrom(entity));
	}
	
}
