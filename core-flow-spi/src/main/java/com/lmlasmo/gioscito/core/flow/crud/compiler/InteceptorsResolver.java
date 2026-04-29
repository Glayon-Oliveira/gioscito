package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InteceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.OutputInteceptor;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

import lombok.NonNull;

public class InteceptorsResolver {

	private InteceptorFactoryRegistry registry;
	
	public InteceptorsResolver(@NonNull InteceptorFactoryRegistry registry) {
		if(!registry.isClosed()) throw new IllegalStateException("The InteceptorFactoryRegistry must be closed");
		
		this.registry = registry;
	}
	
	public Set<InputInteceptor> resolveInput(CollectionScheme collection, CRUDOperationType type) {
		return registry.getInputFactories()
				.stream()
				.filter(f -> f.supports(collection, type))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	public Set<OutputInteceptor> resolveOutput(CollectionScheme collection, CRUDOperationType type) {
		return registry.getOutputFactories()
				.stream()
				.filter(f -> f.supports(collection, type))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
}
