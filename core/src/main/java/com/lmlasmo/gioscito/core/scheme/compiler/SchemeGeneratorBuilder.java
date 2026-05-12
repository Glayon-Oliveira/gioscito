package com.lmlasmo.gioscito.core.scheme.compiler;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.SchemeProcessor;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SchemeGeneratorBuilder {
	
	private FieldParserRegistry parserRegistry;
	private ResourceComponentParserRegistry resourceRegistry;
	private ComponentTransformerRegistry transformerRegistry;
	private ComponentValidatorRegistry validatorRegistry;
	private SchemeLoader loader;
	
	private Set<String> reservedFieldNames;
	
	public static SchemeGeneratorBuilder newInstance() {
		return new SchemeGeneratorBuilder()
				.withRegistry(FieldParserRegistry.open())
				.withRegistry(ResourceComponentParserRegistry.open())
				.withRegistry(ComponentValidatorRegistry.open())
				.withRegistry(ComponentTransformerRegistry.open());
	}
	
	public static SchemeGeneratorBuilder newInstance(SchemeLoader loader) {
		return newInstance()
				.withLoader(loader);
	}
	
	public SchemeGeneratorBuilder withLoader(SchemeLoader loader) {
		this.loader = loader;
		return this;
	}
	
	public SchemeGeneratorBuilder withRegistry(FieldParserRegistry registry) {
		registry.close();
		
		FieldTypeResolver typeResolver = new FieldTypeResolver(registry);
		FieldPropertyResolver propertyResolver = new FieldPropertyResolver(registry);
		FieldConstraintResolver constraintResolver = new FieldConstraintResolver(registry);
				
		this.fieldResolver = new FieldSchemeAssembler(typeResolver, propertyResolver, constraintResolver);
		return this;
	}
	
	public SchemeGeneratorBuilder withRegistry(ResourceComponentParserRegistry registry) {
		registry.close();
		
		this.resourcePropertyResolver = new ResourceComponentResolver(registry);
		return this;
	}
	
	public SchemeGeneratorBuilder withRegistry(ComponentTransformerRegistry registry) {
		registry.close();
		this.transformerRegistry = registry;
		return this;
	}
	
	public SchemeGeneratorBuilder withRegistry(ComponentValidatorRegistry registry) {
		registry.close();
		this.validatorRegistry = registry;
		return this;
	}
	
	public SchemeGeneratorBuilder withReservedTopFieldNames(Set<String> fieldNames) {
		reservedFieldNames = fieldNames;
		return this;
	}
	
	public SchemeGenerator build() {
		CloseableRegistry.closeAllIfOpen(
				parserRegistry, resourceRegistry,
				transformerRegistry, validatorRegistry
				);
		
		FieldSchemeAssembler fieldResolver = buildFieldAssembler();
		
		CollectionSchemeAssembler collectionAssembler = new CollectionSchemeAssembler(fieldResolver, reservedFieldNames);
		StructSchemeAssembler structAssembler = new StructSchemeAssembler(fieldResolver);
		
		ResourceSchemeAssembler resourceAssembler = new ResourceSchemeAssembler(new ResourceComponentResolver(resourceRegistry));
		
		FullSchemeAssembler schemeAssembler = new FullSchemeAssembler(
				collectionAssembler,
				structAssembler, 
				resourceAssembler
				);
		
		SchemeProcessor processor = new SchemeProcessor(validatorRegistry, transformerRegistry);
		
		return new SchemeGenerator(loader, schemeAssembler, processor);
	}
	
	private FieldSchemeAssembler buildFieldAssembler() {
		FieldTypeResolver typeResolver = new FieldTypeResolver(parserRegistry);
		FieldPropertyResolver propertyResolver = new FieldPropertyResolver(parserRegistry);
		FieldConstraintResolver constraintResolver = new FieldConstraintResolver(parserRegistry);
		
		return new FieldSchemeAssembler(typeResolver, propertyResolver, constraintResolver);
	}
	
}
