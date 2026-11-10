package com.lmlasmo.gioscito.core.flow.content.compiler;

import java.util.Collection;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.ContentProcessor;
import com.lmlasmo.gioscito.core.flow.content.ContentProcessorMap;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.StructSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ContentProcessorGenerator {

	@NonNull private ContentProcessorResolver collectionResolver;
	
	public ContentProcessorGenerator(@NonNull GioscitoContext context) {
		this(new ContentProcessorResolver(context));
	}

	public ContentProcessorMap generate(FullSchema fullSchema) {
		Collection<ContentProcessor> processors = fullSchema.getCollections()
				.stream()
				.map(this::generate)
				.collect(Collectors.toSet());
		
		return new ContentProcessorMap(processors);
	}
	
	public ContentProcessorMap generate(FullSchema fullSchema, boolean includStructs) {
		Collection<ContentProcessor> processors = Stream.concat(
				fullSchema.getCollections().stream(),
				fullSchema.getStructs().stream()
				)
		.map(this::generate)
		.collect(Collectors.toSet());
		
		return new ContentProcessorMap(processors);
	}
	
	public ContentProcessor generate(CollectionSchema collectionSchema) {
		return collectionResolver.resolve(collectionSchema);
	}
	
	public ContentProcessor generate(StructSchema structSchema) {
		return collectionResolver.resolve(structSchema);
	}
	
}
