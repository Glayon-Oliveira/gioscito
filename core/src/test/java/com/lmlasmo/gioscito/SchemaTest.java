package com.lmlasmo.gioscito;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.CollectionSchemaAssembler;
import com.lmlasmo.gioscito.core.schema.compiler.FieldConstraintResolver;
import com.lmlasmo.gioscito.core.schema.compiler.FieldPropertyResolver;
import com.lmlasmo.gioscito.core.schema.compiler.FieldSchemaAssembler;
import com.lmlasmo.gioscito.core.schema.compiler.FieldTypeResolver;
import com.lmlasmo.gioscito.core.schema.compiler.FullSchemaAssembler;
import com.lmlasmo.gioscito.core.schema.compiler.PipeAssembler;
import com.lmlasmo.gioscito.core.schema.compiler.PipeInputResolver;
import com.lmlasmo.gioscito.core.schema.compiler.PipeOutputResolver;
import com.lmlasmo.gioscito.core.schema.compiler.PipeStepsResolver;
import com.lmlasmo.gioscito.core.schema.compiler.ResourceComponentResolver;
import com.lmlasmo.gioscito.core.schema.compiler.ResourceSchemaAssembler;
import com.lmlasmo.gioscito.core.schema.compiler.SchemaGenerator;
import com.lmlasmo.gioscito.core.schema.compiler.StepTemplateRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.StructSchemaAssembler;
import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.DefaultPropertyOptionValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.DefaultPropertyValidator;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.SchemaProcessor;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.SchemaProviderImpl;

public class SchemaTest {

	public static final Map<String, Object> SCHEMA;
	
	static {
		SCHEMA = new HashMap<>(Map.of(
				"collections", Map.of(
						"test", Map.of(
								"field", "struct:test"
								)
						),
				
				"structs", Map.of(
						"test", Map.of()
						),
				
				"pipe", Map.of(
						"TESTE", new HashMap<>(Map.of(
								"command", List.of("test"),
								"method", "GET",
								"input", Map.of(
										"collection", "test",
										"query", List.of(),
										"body", "normal",
										"param", Map.of(),
										"headers", List.of()
										),
								"steps", List.of(),
								"output", Map.of(
										"limit", Map.of(
												"max", 100
												)
										)
								))
						)
				));
	}
	
	
	@Test
	public void load() {
		SchemaGenerator generator = new SchemaGenerator(
				fullSchemaAssembler(),
				schemaProcessor()
				);
		
		
		assertDoesNotThrow(() -> generator.generate(SCHEMA));
	}
	
	private FullSchemaAssembler fullSchemaAssembler() {
		FieldParserRegistry parserRegistry = FieldParserRegistry.open();
		DefaultPropertyOptionParserRegistry defaultParserRegistry = DefaultPropertyOptionParserRegistry.open();
		
		FieldTypeResolver typeResolver = new FieldTypeResolver(FieldParserRegistry.open());
		FieldPropertyResolver propertyResolver = new FieldPropertyResolver(parserRegistry, new DefaultPropertyParser(defaultParserRegistry));
		FieldConstraintResolver constraintResolver = new FieldConstraintResolver(parserRegistry);
		
		FieldSchemaAssembler fieldAssembler = new FieldSchemaAssembler(typeResolver, propertyResolver, constraintResolver);
		
		return new FullSchemaAssembler(
				new CollectionSchemaAssembler(fieldAssembler),
				new StructSchemaAssembler(fieldAssembler),
				new ResourceSchemaAssembler(new ResourceComponentResolver(ResourceComponentParserRegistry.open())),
				new PipeAssembler(
					new PipeInputResolver(), 
					new PipeOutputResolver(),
					new PipeStepsResolver(StepTemplateRegistry.open()))
				);
	}
	
	private SchemaProcessor schemaProcessor() {
		return new SchemaProcessor(
				ComponentValidatorRegistry.open(),
				ComponentTransformerRegistry.open(),
				new SchemaProviderImpl(),
				new DefaultPropertyValidator(
						FieldContentParserFactoryRegistry.open(),
						FieldContentValidatorFactoryRegistry.open(),
						DefaultPropertyOptionValidatorRegistry.open())
				);
	}
	
}
