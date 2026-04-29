package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InterceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.OutputInterceptor;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;

import lombok.NonNull;

public class InterceptorsResolver {

	private InterceptorFactoryRegistry registry;
	
	public InterceptorsResolver(@NonNull InterceptorFactoryRegistry registry) {
		if(!registry.isClosed()) throw new IllegalStateException("The InterceptorFactoryRegistry must be closed");
		
		this.registry = registry;
	}
	
	public Set<InputInterceptor> resolveInput(CollectionSchema collection, CRUDOperationType type) {
		return registry.getInputFactories()
				.stream()
				.filter(f -> f.supports(collection, type))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	public Set<OutputInterceptor> resolveOutput(CollectionSchema collection, CRUDOperationType type) {
		return registry.getOutputFactories()
				.stream()
				.filter(f -> f.supports(collection, type))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
}
