package com.lmlasmo.gioscito.core;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.util.AbstractRegistration;

public interface BaseContext {

	public Set<? extends AbstractRegistration> getRegistrations();

	public Set<Object> getRequiredEntities();
	
	public SchemaProvider getSchemaProvider();
	
	public boolean isClosed();

    public default Set<Class<?>> requires() {
        return getRegistrations().stream()
                .flatMap(registration -> registration.requires().stream())
                .collect(Collectors.toSet());
    }
	
}
