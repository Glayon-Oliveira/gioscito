package com.lmlasmo.gioscito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.lmlasmo.gioscito.core.flow.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.compiler.CollectionContentProcessorGenerator;
import com.lmlasmo.gioscito.core.flow.content.compiler.CollectionContentProcessorGeneratorBuilder;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FieldProperty;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.compiler.SchemaGenerator;
import com.lmlasmo.gioscito.core.schema.compiler.SchemaGeneratorBuilder;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.registration.DefaultPropertyCommonModule;
import com.lmlasmo.gioscito.schema.property.DefaultProperty;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionValidatorRegistry;
import com.lmlasmo.gioscito.schema.type.StringType;
import com.lmlasmo.gioscito.tool.ContentTestTool;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

@TestInstance(Lifecycle.PER_CLASS)
public class DefaultPropertyTest {
	
	private SchemaGenerator schemaGenerator;
	private CollectionContentProcessorGenerator contentProcessorGenerator;
	
	@BeforeAll
	protected void setup() {
		SchemaTestTool schemaTestTool = new SchemaTestTool();
		ContentTestTool contentTestTool = new ContentTestTool();
		
		FieldParserRegistry parserRegistry = schemaTestTool.getFieldParserRegistry();
		ComponentValidatorRegistry validatorRegistry = schemaTestTool.getValidatorRegistry();
		
		schemaTestTool.register();
		
		DefaultPropertyOptionParserRegistry optionParserRegistry = DefaultPropertyOptionParserRegistry.open();
		DefaultPropertyOptionValidatorRegistry optionValidatorRegistry = DefaultPropertyOptionValidatorRegistry.open();
		
		FieldContentParserFactoryRegistry contentParserRegistry = contentTestTool.getParserRegistry();
		FieldContentValidatorFactoryRegistry contentValidatorRegistry = contentTestTool.getValidatorRegistry();
		FieldContentTransformerFactoryRegistry contentTransformerRegistry = contentTestTool.getTransformerRegistry();
		AttributeContentFactoryRegistry attributeRegistry = contentTestTool.getAttributeRegistry();
		
		contentTestTool.register();

		DefaultPropertyCommonModule module = new DefaultPropertyCommonModule();
		module.add(parserRegistry);
		module.add(validatorRegistry);
		module.add(optionParserRegistry);
		module.add(optionValidatorRegistry);
		module.add(contentParserRegistry);
		module.add(contentValidatorRegistry);
		module.add(contentTransformerRegistry);
		module.register();	
		
		this.schemaGenerator = SchemaGeneratorBuilder.newInstance(schemaTestTool.yaml())
				.withRegistry(parserRegistry)
				.withRegistry(validatorRegistry)
				.withRegistry(schemaTestTool.getResourceParserRegistry())
				.withRegistry(schemaTestTool.getTransformerRegistry())
				.build();
		
		this.contentProcessorGenerator = CollectionContentProcessorGeneratorBuilder.newInstance()
				.with(contentParserRegistry)
				.with(contentTransformerRegistry)
				.with(contentValidatorRegistry)
				.with(attributeRegistry)
				.build();
	}

	@Test
	void loadDefaultProperty() throws IOException {
		FullSchema fullSchema = generateSchema("/schema/property/test-default.yaml");
		
		assertTrue(hasDefault(fullSchema));
	}
	
	@Test
	void noApplyDefaultProperty() throws IOException {
		FullSchema fullSchema = generateSchema("/schema/property/test-default.yaml");

		CollectionContentProcessorMap processorMap = contentProcessorGenerator.generate(fullSchema);
		
		Object value = "value";

		for (CollectionSchema collection : fullSchema.getCollections()) {
			Map<String, Object> content = ContentTestTool.buildContent(collection, StringType.class, f -> value);
			
			Content processed = processorMap.get(collection.getName())
					.process(new Content(content));
			
			for (FieldSchema field : collection.getFields()) {
				if(!content.containsKey(field.getName())) {
					continue;
				}
				
				DefaultProperty defaultProperty = field.getProperties()
						.stream()
						.filter(DefaultProperty.class::isInstance)
						.map(DefaultProperty.class::cast)
						.findFirst()
						.get();
				
				Object defaultValue = defaultProperty.getOption().resolveDefault(field).apply(value);
				
				assertEquals(defaultValue, processed.getValue(field.getName()));
			}
		}
	}
	
	@Test
	void applyDefaultProperty() throws IOException {
		FullSchema fullSchema = generateSchema("/schema/property/test-default.yaml");

		CollectionContentProcessorMap processorMap = contentProcessorGenerator.generate(fullSchema);

		for (CollectionSchema collection : fullSchema.getCollections()) {
			Map<String, Object> content = ContentTestTool.buildContent(collection, FieldType.class, f -> null);
			
			Content processed = processorMap.get(collection.getName())
					.process(new Content(content));
			
			for (FieldSchema field : collection.getFields()) {
				assertNotNull(processed.getValue(field.getName()));
			}
		}
	}
	
	private boolean hasDefault(FullSchema fullSchema) {
		Predicate<FieldProperty> matcher = fp -> fp instanceof DefaultProperty;
		
		boolean collections = fullSchema.getCollections().stream()
			.flatMap(c -> c.getFields().stream())
			.flatMap(f -> f.getProperties().stream())
			.anyMatch(matcher);

		boolean structs = fullSchema.getStructs().stream()
			.flatMap(c -> c.getFields().stream())
			.flatMap(f -> f.getProperties().stream())
			.anyMatch(matcher);

		return collections || structs;
	}
	
	public FullSchema generateSchema(String schemaPath) throws IOException {
		InputStream input = getClass().getResourceAsStream(schemaPath);

		File file = File.createTempFile("target/test/schema", new Random().nextInt()+".yaml");

		file.deleteOnExit();

		try (FileOutputStream output = new FileOutputStream(file)) {
			input.transferTo(output);
		}

		return schemaGenerator.generate(file);
	}
	
}
