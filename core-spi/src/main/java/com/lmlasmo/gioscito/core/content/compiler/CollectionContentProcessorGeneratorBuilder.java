package com.lmlasmo.gioscito.core.content.compiler;

import com.lmlasmo.gioscito.core.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.ResourceContentOperatorRegistry;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CollectionContentProcessorGeneratorBuilder {
	
	private FieldContentParserFactoryRegistry fieldParserRegistry;
	private FieldContentValidatorFactoryRegistry fieldValidatorRegistry;
	private FieldContentTransformerFactoryRegistry fieldTransformerRegistry;
	
	private ResourceContentOperatorRegistry resourceRegistry;
	private AttributeContentFactoryRegistry attributeRegistry;
	
	public static CollectionContentProcessorGeneratorBuilder newInstance() {
		return new CollectionContentProcessorGeneratorBuilder();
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
	
	public CollectionContentProcessorGeneratorBuilder with(@NonNull ResourceContentOperatorRegistry registry) {
		this.resourceRegistry = registry;
		return this;
	}
	
	public CollectionContentProcessorGeneratorBuilder with(@NonNull AttributeContentFactoryRegistry registry) {
		this.attributeRegistry = registry;
		return this;
	}
	
	public CollectionContentProcessorGenerator build() {
		FieldContentParserResolver fieldParserResolver = new FieldContentParserResolver(fieldParserRegistry);
		FieldContentValidatorResolver fieldValidatorResolver = new FieldContentValidatorResolver(fieldValidatorRegistry);
		FieldContentTransformerResolver fieldTransformerResolver = new FieldContentTransformerResolver(fieldTransformerRegistry);
		
		ResourceContentOperatorResolver resourceResolver = new ResourceContentOperatorResolver(resourceRegistry);
		AttributeContentResolver attributeResolver = new AttributeContentResolver(attributeRegistry);
		
		CollectionContentResolver collectionResolver = new CollectionContentResolver(
				fieldParserResolver,
				fieldValidatorResolver,
				fieldTransformerResolver,
				resourceResolver,
				attributeResolver
				);
		
		return new CollectionContentProcessorGenerator(collectionResolver);
	}
	
}
