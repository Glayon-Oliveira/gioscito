package com.lmlasmo.gioscito.core.flow.content.compiler;

import java.util.Collection;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.CollectionContentProcessor;
import com.lmlasmo.gioscito.core.flow.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentProcessorGenerator {

	@NonNull private CollectionContentResolver collectionResolver;
	
	public CollectionContentProcessorGenerator(@NonNull GioscitoContext context) {
		this(new CollectionContentResolver(context));
	}

	public CollectionContentProcessorMap generate(FullSchema fullSchema) {
		Collection<CollectionContentProcessor> processors = fullSchema.getCollections()
				.stream()
				.map(this::generate)
				.collect(Collectors.toSet());
		
		return new CollectionContentProcessorMap(processors);
	}
	
	public CollectionContentProcessor generate(CollectionSchema collectionSchema) {
		return collectionResolver.resolve(collectionSchema);
	}
	
}
