package com.lmlasmo.gioscito.core.flow.content.compiler;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.AttributeContentTransformer;
import com.lmlasmo.gioscito.core.flow.content.AttributeContentValidator;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AttributeContentResolver {

	@NonNull private AttributeContentFactoryRegistry registry;
	
	public AttributeContentResolver(@NonNull GioscitoContext context) {
		this(context.getAttributeContentFactoryRegistry());
	}
	
	public Set<AttributeContentValidator> resolveValidators(CollectionSchema collection) {
		return registry.getValidatorFactories().stream()
				.filter(f -> f.supports(collection))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	public Set<AttributeContentTransformer> resolveTransformer(CollectionSchema collection) {
		return registry.getTransformerFactories().stream()
				.filter(f -> f.supports(collection))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
}
