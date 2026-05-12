package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.SchemaProcessor;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SchemaGeneratorBuilder {
	
	private FieldParserRegistry parserRegistry;
	private ResourceComponentParserRegistry resourceRegistry;
	private ComponentTransformerRegistry transformerRegistry;
	private ComponentValidatorRegistry validatorRegistry;
	private SchemaLoader loader;
	
	private Set<String> reservedFieldNames;
	
	public static SchemaGeneratorBuilder newInstance() {
		return new SchemaGeneratorBuilder()
				.withRegistry(FieldParserRegistry.open())
				.withRegistry(ResourceComponentParserRegistry.open())
				.withRegistry(ComponentValidatorRegistry.open())
				.withRegistry(ComponentTransformerRegistry.open());
	}
	
	public static SchemaGeneratorBuilder newInstance(SchemaLoader loader) {
		return newInstance()
				.withLoader(loader);
	}
	
	public SchemaGeneratorBuilder withLoader(SchemaLoader loader) {
		this.loader = loader;
		return this;
	}
	
	public SchemaGeneratorBuilder withRegistry(FieldParserRegistry registry) {
		this.parserRegistry = registry;
		return this;
	}
	
	public SchemaGeneratorBuilder withRegistry(ResourceComponentParserRegistry registry) {
		this.resourceRegistry = registry;
		return this;
	}
	
	public SchemaGeneratorBuilder withRegistry(ComponentTransformerRegistry registry) {
		this.transformerRegistry = registry;
		return this;
	}
	
	public SchemaGeneratorBuilder withRegistry(ComponentValidatorRegistry registry) {
		this.validatorRegistry = registry;
		return this;
	}
	
	public SchemaGeneratorBuilder withReservedTopFieldNames(Set<String> fieldNames) {
		reservedFieldNames = fieldNames;
		return this;
	}
	
	public SchemaGenerator build() {
		CloseableRegistry.closeAllIfOpen(
				parserRegistry, resourceRegistry,
				transformerRegistry, validatorRegistry
				);
		
		FieldSchemaAssembler fieldResolver = buildFieldAssembler();
		
		CollectionSchemaAssembler collectionAssembler = new CollectionSchemaAssembler(fieldResolver, reservedFieldNames);
		StructSchemaAssembler structAssembler = new StructSchemaAssembler(fieldResolver);
		
		ResourceSchemaAssembler resourceAssembler = new ResourceSchemaAssembler(new ResourceComponentResolver(resourceRegistry));
		
		FullSchemaAssembler schemaAssembler = new FullSchemaAssembler(
				collectionAssembler,
				structAssembler, 
				resourceAssembler
				);
		
		SchemaProcessor processor = new SchemaProcessor(validatorRegistry, transformerRegistry);
		
		return new SchemaGenerator(loader, schemaAssembler, processor);
	}
	
	private FieldSchemaAssembler buildFieldAssembler() {
		FieldTypeResolver typeResolver = new FieldTypeResolver(parserRegistry);
		FieldPropertyResolver propertyResolver = new FieldPropertyResolver(parserRegistry);
		FieldConstraintResolver constraintResolver = new FieldConstraintResolver(parserRegistry);
		
		return new FieldSchemaAssembler(typeResolver, propertyResolver, constraintResolver);
	}
	
}
