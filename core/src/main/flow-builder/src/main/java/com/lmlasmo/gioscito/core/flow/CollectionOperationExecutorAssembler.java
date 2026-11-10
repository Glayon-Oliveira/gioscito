package com.lmlasmo.gioscito.core.flow;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.UnknownFieldVerifier;
import com.lmlasmo.gioscito.core.flow.data.PsQueryProducer;
import com.lmlasmo.gioscito.core.flow.data.PsQueryProducerAssembler;
import com.lmlasmo.gioscito.core.flow.filter.FilterChain;
import com.lmlasmo.gioscito.core.flow.filter.FilterChainAssembler;
import com.lmlasmo.gioscito.core.flow.filter.FilterFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.SystemField;

import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@AllArgsConstructor
public class CollectionOperationExecutorAssembler {
	
	@NonNull private FilterFactoryRegistry filterFactoryRegistry;
	@NonNull private CollectionOperationHandlerAssembler operationHandlerAssembler;
	@NonNull private PsQueryProducerAssembler queryProducerAssembler;
	private Set<SystemField> systemFields = new HashSet<>();
	
	public CollectionOperationExecutorAssembler(@NonNull GioscitoContext context) {
		this(
			context.getFilterFactoryRegistry(),
			new CollectionOperationHandlerAssembler(context),
			new PsQueryProducerAssembler(context),
			context.getCollectionReservedFieldNames()
				.stream()
				.collect(Collectors.toSet())
		);
	}
	
	public CollectionOperationExecutorMap assembler(FullSchema schema) {
		Set<CollectionOperationExecutor> executors = new HashSet<>();
		
		for(CollectionSchema collection: schema.getCollections()) {						
			executors.add(assemble(collection));
		}
		
		return new CollectionOperationExecutorMap(executors);
	}
	
	private CollectionOperationExecutor assemble(CollectionSchema collection) {
		String name = collection.getName();
		
		FilterChain filterChain = new FilterChainAssembler(filterFactoryRegistry)
				.assemble(collection);
		
		CollectionOperationHandler operationHandler = operationHandlerAssembler.assemble(collection);
		UnknownFieldVerifier verifier = new UnknownFieldVerifier(collection, systemFields);
		PsQueryProducer queryProducer = queryProducerAssembler.assemble(collection);
		
		return new CollectionOperationExecutor(
				name, verifier, queryProducer, operationHandler, filterChain
				);
	}
	
}
