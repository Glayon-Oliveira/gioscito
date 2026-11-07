package com.lmlasmo.gioscito.core.flow.content.compiler;

import com.lmlasmo.gioscito.core.flow.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CollectionContentProcessorGeneratorBuilder {
	
	private FieldContentParserFactoryRegistry fieldParserRegistry;
	private FieldContentValidatorFactoryRegistry fieldValidatorRegistry;
	private FieldContentTransformerFactoryRegistry fieldTransformerRegistry;
	
	private AttributeContentFactoryRegistry attributeRegistry;
	
	public static CollectionContentProcessorGeneratorBuilder newInstance() {
		return new CollectionContentProcessorGeneratorBuilder()
				.with(FieldContentParserFactoryRegistry.open())
				.with(FieldContentValidatorFactoryRegistry.open())
				.with(FieldContentTransformerFactoryRegistry.open())
				.with(AttributeContentFactoryRegistry.open());
	}
	
	public CollectionContentProcessorGeneratorBuilder with(@NonNull FieldContentParserFactoryRegistry registry) {
		fieldParserRegistry = registry;
		return this;
	}
	
	public CollectionContentProcessorGeneratorBuilder with(@NonNull FieldContentValidatorFactoryRegistry registry) {
		this.fieldValidatorRegistry = registry;
		return this;
	}
	
	public CollectionContentProcessorGeneratorBuilder with(@NonNull FieldContentTransformerFactoryRegistry registry) {
		this.fieldTransformerRegistry = registry;
		return this;
	}
	
	public CollectionContentProcessorGeneratorBuilder with(@NonNull AttributeContentFactoryRegistry registry) {
		this.attributeRegistry = registry;
		return this;
	}
	
	public CollectionContentProcessorGenerator build() {
		CloseableRegistry.closeAllIfOpen(
				fieldParserRegistry, attributeRegistry,
				fieldValidatorRegistry, fieldTransformerRegistry
				);
		
		FieldContentParserResolver fieldParserResolver = new FieldContentParserResolver(fieldParserRegistry);
		FieldContentValidatorResolver fieldValidatorResolver = new FieldContentValidatorResolver(fieldValidatorRegistry);
		FieldContentTransformerResolver fieldTransformerResolver = new FieldContentTransformerResolver(fieldTransformerRegistry);
		
		AttributeContentResolver attributeResolver = new AttributeContentResolver(attributeRegistry);
		
		CollectionContentResolver collectionResolver = new CollectionContentResolver(
				fieldParserResolver,
				fieldValidatorResolver,
				fieldTransformerResolver,
				attributeResolver
				);
		
		return new CollectionContentProcessorGenerator(collectionResolver);
	}
	
}
