package com.lmlasmo.gioscito.core.content.compiler;

import java.util.Collection;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.CollectionContentProcessor;
import com.lmlasmo.gioscito.core.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentProcessorGenerator {

	@NonNull private CollectionContentResolver collectionResolver;

	public CollectionContentProcessorMap generate(FullSchema fullSchema) {
		Collection<CollectionContentProcessor> processors = fullSchema.getCollections()
				.stream()
				.map(collectionResolver::resolve)
				.collect(Collectors.toSet());
		
		return new CollectionContentProcessorMap(processors);
	}
	
}
