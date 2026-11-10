package com.lmlasmo.gioscito.core;

import java.util.Set;
import java.util.stream.Collectors;

public class MissingEntitiesException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	public MissingEntitiesException(Set<Class<?>> missing) {
		super(buildMessage(missing));
	}
	
	private static String buildMessage(Set<Class<?>> missing) {
		return "Follow the missing required entities: " +
				missing.stream()
				.map(Class::getName)
				.collect(Collectors.joining(","));
		
	}

}
