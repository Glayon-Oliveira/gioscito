package com.lmlasmo.gioscito.core.content.compiler;

import java.util.Collection;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.CollectionContentProcessor;
import com.lmlasmo.gioscito.core.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentProcessorGenerator {

	@NonNull private CollectionContentResolver collectionResolver;

	public CollectionContentProcessorMap generate(FullScheme fullScheme) {
		Collection<CollectionContentProcessor> processors = fullScheme.getCollections()
				.stream()
				.map(c -> collectionResolver.resolve(fullScheme, c))
				.collect(Collectors.toSet());
		
		return new CollectionContentProcessorMap(processors);
	}
	
}
