package com.lmlasmo.gioscito.core.flow;

import java.util.HashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.content.UnknownFieldVerifier;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsQueryProducer;
import com.lmlasmo.gioscito.core.flow.data.PsQueryProducerAssembler;
import com.lmlasmo.gioscito.core.flow.data.PsQueryProducerAssemblerBuilder;
import com.lmlasmo.gioscito.core.flow.filter.FilterChain;
import com.lmlasmo.gioscito.core.flow.filter.FilterChainAssembler;
import com.lmlasmo.gioscito.core.flow.filter.FilterFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.system.SystemField;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

public class CollectionOperationExecutorMapBuilder {
	
	private FilterFactoryRegistry filterFactoryRegistry;
	private CollectionOperationHandlerAssembler operationHandlerAssembler;
	private PsQueryProducerAssembler queryProducerAssembler;
	private Set<SystemField> systemFields;
	
	public static CollectionOperationExecutorMapBuilder newInstance() {
		return new CollectionOperationExecutorMapBuilder()
				.with(FilterFactoryRegistry.open())
				.with(CollectionOperationHandlerAssemblerBuilder.newInstance().build())
				.with(PsQueryProducerAssemblerBuilder.newInstance().build())
				.with(Set.of());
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
	
	public CollectionOperationExecutorMapBuilder with(PsQueryProducerAssembler assembler) {
		this.queryProducerAssembler = assembler;
		return this;
	}
	
	public CollectionOperationExecutorMap build(FullSchema fullSchema, CRUDRepository repository) {
		CloseableRegistry.closeAllIfOpen(filterFactoryRegistry);
		
		Set<CollectionOperationExecutor> executors = new HashSet<>();
		
		for(CollectionSchema collection: fullSchema.getCollections()) {						
			executors.add(assemble(collection, repository));
		}
		
		return new CollectionOperationExecutorMap(executors);
	}
	
	private CollectionOperationExecutor assemble(CollectionSchema collection, CRUDRepository repository) {
		String name = collection.getName();
		
		FilterChain filterChain = new FilterChainAssembler(filterFactoryRegistry)
				.assemble(collection);
		
		CollectionOperationHandler operationHandler = operationHandlerAssembler.assemble(collection, repository);
		UnknownFieldVerifier verifier = new UnknownFieldVerifier(collection, systemFields);
		PsQueryProducer queryProducer = queryProducerAssembler.assemble(collection);
		
		return new CollectionOperationExecutor(
				name, verifier, queryProducer, operationHandler, filterChain
				);
	}
	
}
