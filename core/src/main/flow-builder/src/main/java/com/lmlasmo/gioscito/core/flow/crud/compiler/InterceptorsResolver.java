package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InterceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.OutputInterceptor;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class InterceptorsResolver {

	@NonNull private InterceptorFactoryRegistry registry;
	
	public InterceptorsResolver(@NonNull GioscitoContext context) {
		this.registry = context.getInterceptorFactoryRegistry();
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
