package com.lmlasmo.gioscito.core.flow;

import java.util.HashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.content.UnknownFieldVerifier;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.filter.FilterChain;
import com.lmlasmo.gioscito.core.flow.filter.FilterChainAssembler;
import com.lmlasmo.gioscito.core.flow.filter.FilterFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.security.SecurityFilterChain;
import com.lmlasmo.gioscito.core.flow.security.SecurityFilterChainAssembler;
import com.lmlasmo.gioscito.core.flow.security.SecurityFilterFactoryRegistry;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

public class CollectionOperationExecutorMapBuilder {
	
	private SecurityFilterFactoryRegistry securityFilterFactoryRegistry;
	private FilterFactoryRegistry filterFactoryRegistry;
	private CollectionOperationHandlerAssembler operationHandlerAssembler;
	
	public static CollectionOperationExecutorMapBuilder newInstance() {
		return new CollectionOperationExecutorMapBuilder()
				.with(SecurityFilterFactoryRegistry.open())
				.with(FilterFactoryRegistry.open())
				.with(CollectionOperationHandlerAssemblerBuilder.newInstance().build());
	}
	
	public CollectionOperationExecutorMapBuilder with(SecurityFilterFactoryRegistry registry) {
		this.securityFilterFactoryRegistry = registry;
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
		if(!securityFilterFactoryRegistry.isClosed()) securityFilterFactoryRegistry.close();
		if(!filterFactoryRegistry.isClosed()) filterFactoryRegistry.close();
		
		Set<CollectionOperationExecutor> executors = new HashSet<>();
		
		for(CollectionScheme collection: fullScheme.getCollections()) {						
			executors.add(assemble(collection, repository));
		}
		
		return new CollectionOperationExecutorMap(executors);
	}
	
	private CollectionOperationExecutor assemble(CollectionScheme collection, CRUDRepository repository) {
		String name = collection.getName();
		
		SecurityFilterChain securityFilterChain = new SecurityFilterChainAssembler(securityFilterFactoryRegistry)
				.assemble(collection);
		
		FilterChain filterChain = new FilterChainAssembler(filterFactoryRegistry)
				.assemble(collection);
		
		CollectionOperationHandler operationHandler = operationHandlerAssembler.assemble(collection, repository);
		UnknownFieldVerifier verifier = new UnknownFieldVerifier(collection);
		
		return new CollectionOperationExecutor(
				name, verifier, operationHandler, securityFilterChain, filterChain
				);
	}
	
}
