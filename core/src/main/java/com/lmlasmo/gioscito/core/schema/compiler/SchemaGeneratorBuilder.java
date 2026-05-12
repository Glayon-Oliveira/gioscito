package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.SchemaProcessor;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SchemaGeneratorBuilder {
	
	private FieldSchemaAssembler fieldResolver;
	private ResourceComponentResolver resourcePropertyResolver;
	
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
		registry.close();
		
		FieldTypeResolver typeResolver = new FieldTypeResolver(registry);
		FieldPropertyResolver propertyResolver = new FieldPropertyResolver(registry);
		FieldConstraintResolver constraintResolver = new FieldConstraintResolver(registry);
				
		this.fieldResolver = new FieldSchemaAssembler(typeResolver, propertyResolver, constraintResolver);;
		return this;
	}
	
	public SchemaGeneratorBuilder withRegistry(ResourceComponentParserRegistry registry) {
		registry.close();
		
		this.resourcePropertyResolver = new ResourceComponentResolver(registry);
		return this;
	}
	
	public SchemaGeneratorBuilder withRegistry(ComponentTransformerRegistry registry) {
		registry.close();
		this.transformerRegistry = registry;
		return this;
	}
	
	public SchemaGeneratorBuilder withRegistry(ComponentValidatorRegistry registry) {
		registry.close();
		this.validatorRegistry = registry;
		return this;
	}
	
	public SchemaGeneratorBuilder withReservedTopFieldNames(Set<String> fieldNames) {
		reservedFieldNames = fieldNames;
		return this;
	}
	
	public SchemaGenerator build() {		
		CollectionSchemaAssembler collectionAssembler = new CollectionSchemaAssembler(fieldResolver, reservedFieldNames);
		StructSchemaAssembler structAssembler = new StructSchemaAssembler(fieldResolver);
		ResourceSchemaAssembler resourceAssembler = new ResourceSchemaAssembler(resourcePropertyResolver);
		
		FullSchemaAssembler schemaAssembler = new FullSchemaAssembler(
				collectionAssembler,
				structAssembler, 
				resourceAssembler
				);
		
		SchemaProcessor processor = new SchemaProcessor(validatorRegistry, transformerRegistry);
		
		return new SchemaGenerator(loader, schemaAssembler, processor);
	}
	
}
