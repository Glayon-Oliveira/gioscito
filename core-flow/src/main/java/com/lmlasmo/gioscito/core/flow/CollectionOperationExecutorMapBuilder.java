package com.lmlasmo.gioscito.core.flow;

import java.util.HashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.content.UnknownFieldVerifier;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.filter.FilterChain;
import com.lmlasmo.gioscito.core.flow.filter.FilterChainAssembler;
import com.lmlasmo.gioscito.core.flow.filter.FilterFactoryRegistry;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.system.SystemField;

public class CollectionOperationExecutorMapBuilder {
	
	private FilterFactoryRegistry filterFactoryRegistry;
	private CollectionOperationHandlerAssembler operationHandlerAssembler;
	private Set<SystemField> systemFields;
	
	public static CollectionOperationExecutorMapBuilder newInstance() {
		return new CollectionOperationExecutorMapBuilder()
				.with(FilterFactoryRegistry.open())
				.with(CollectionOperationHandlerAssemblerBuilder.newInstance().build());
	}
	
	public CollectionOperationExecutorMapBuilder with(Set<SystemField> systemFields) {
		this.systemFields = systemFields;
		return this;
	}
	
	public CollectionOperationExecutorMapBuilder with(FilterFactoryRegistry registry) {
		this.filterFactoryRegistry = registry;
		return this;
	}
	
	public CollectionOperationExecutorMapBuilder with(CollectionOperationHandlerAssembler operationHandlerAssembler) {
		this.operationHandlerAssembler = operationHandlerAssembler;
		return this;
	}
	
	public CollectionOperationExecutorMap build(FullScheme fullScheme, CRUDRepository repository) {
		if(!filterFactoryRegistry.isClosed()) filterFactoryRegistry.close();
		
		Set<CollectionOperationExecutor> executors = new HashSet<>();
		
		for(CollectionScheme collection: fullScheme.getCollections()) {						
			executors.add(assemble(collection, repository));
		}
		
		return new CollectionOperationExecutorMap(executors);
	}
	
	private CollectionOperationExecutor assemble(CollectionScheme collection, CRUDRepository repository) {
		String name = collection.getName();
		
		FilterChain filterChain = new FilterChainAssembler(filterFactoryRegistry)
				.assemble(collection);
		
		CollectionOperationHandler operationHandler = operationHandlerAssembler.assemble(collection, repository);
		UnknownFieldVerifier verifier = new UnknownFieldVerifier(collection, systemFields);
		
		return new CollectionOperationExecutor(
				name, verifier, operationHandler, filterChain
				);
	}
	
}
