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

import com.lmlasmo.gioscito.core.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.content.compiler.CollectionContentProcessorGenerator;
import com.lmlasmo.gioscito.core.content.compiler.CollectionContentProcessorGeneratorBuilder;
import com.lmlasmo.gioscito.core.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.SchemeGenerator;
import com.lmlasmo.gioscito.core.scheme.compiler.SchemeGeneratorBuilder;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.registration.DefaultPropertyModule;
import com.lmlasmo.gioscito.scheme.property.defaultproperty.DefaultProperty;
import com.lmlasmo.gioscito.scheme.property.defaultproperty.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.scheme.property.defaultproperty.DefaultPropertyOptionValidatorRegistry;
import com.lmlasmo.gioscito.scheme.type.StringType;
import com.lmlasmo.gioscito.tool.ContentTestTool;
import com.lmlasmo.gioscito.tool.SchemeTestTool;

@TestInstance(Lifecycle.PER_CLASS)
public class DefaultPropertyTest {
	
	private SchemeGenerator schemeGenerator;
	private CollectionContentProcessorGenerator contentProcessorGenerator;
	
	@BeforeAll
	protected void setup() {
		SchemeTestTool schemeTestTool = new SchemeTestTool();
		ContentTestTool contentTestTool = new ContentTestTool();
		
		FieldParserRegistry parserRegistry = schemeTestTool.getFieldParserRegistry();
		ComponentValidatorRegistry validatorRegistry = schemeTestTool.getValidatorRegistry();
		
		schemeTestTool.register();
		
		DefaultPropertyOptionParserRegistry optionParserRegistry = DefaultPropertyOptionParserRegistry.open();
		DefaultPropertyOptionValidatorRegistry optionValidatorRegistry = DefaultPropertyOptionValidatorRegistry.open();
		
		FieldContentParserFactoryRegistry contentParserRegistry = contentTestTool.getParserRegistry();
		FieldContentValidatorFactoryRegistry contentValidatorRegistry = contentTestTool.getValidatorRegistry();
		FieldContentTransformerFactoryRegistry contentTransformerRegistry = contentTestTool.getTransformerRegistry();
		AttributeContentFactoryRegistry attributeRegistry = contentTestTool.getAttributeRegistry();
		
		contentTestTool.register();

		DefaultPropertyModule module = new DefaultPropertyModule();
		module.add(parserRegistry);
		module.add(validatorRegistry);
		module.add(optionParserRegistry);
		module.add(optionValidatorRegistry);
		module.add(contentParserRegistry);
		module.add(contentValidatorRegistry);
		module.add(contentTransformerRegistry);
		module.register();	
		
		this.schemeGenerator = SchemeGeneratorBuilder.newInstance(schemeTestTool.yaml())
				.withRegistry(parserRegistry)
				.withRegistry(validatorRegistry)
				.withRegistry(schemeTestTool.getResourceParserRegistry())
				.withRegistry(schemeTestTool.getTransformerRegistry())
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
		FullScheme fullScheme = generateScheme("/scheme/property/test-default.yaml");
		
		assertTrue(hasDefault(fullScheme));
	}
	
	@Test
	void noApplyDefaultProperty() throws IOException {
		FullScheme fullScheme = generateScheme("/scheme/property/test-default.yaml");

		CollectionContentProcessorMap processorMap = contentProcessorGenerator.generate(fullScheme);
		
		Object value = "value";

		for (CollectionScheme collection : fullScheme.getCollections()) {
			Map<String, Object> content = ContentTestTool.buildContent(collection, StringType.class, f -> value);
			
			Content processed = processorMap.get(collection.getName())
					.process(new Content(content));
			
			for (FieldScheme field : collection.getFields()) {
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
		FullScheme fullScheme = generateScheme("/scheme/property/test-default.yaml");

		CollectionContentProcessorMap processorMap = contentProcessorGenerator.generate(fullScheme);

		for (CollectionScheme collection : fullScheme.getCollections()) {
			Map<String, Object> content = ContentTestTool.buildContent(collection, FieldType.class, f -> null);
			
			Content processed = processorMap.get(collection.getName())
					.process(new Content(content));
			
			for (FieldScheme field : collection.getFields()) {
				assertNotNull(processed.getValue(field.getName()));
			}
		}
	}
	
	private boolean hasDefault(FullScheme fullScheme) {
		Predicate<FieldProperty> matcher = fp -> fp instanceof DefaultProperty;
		
		boolean collections = fullScheme.getCollections().stream()
			.flatMap(c -> c.getFields().stream())
			.flatMap(f -> f.getProperties().stream())
			.anyMatch(matcher);

		boolean structs = fullScheme.getStructs().stream()
			.flatMap(c -> c.getFields().stream())
			.flatMap(f -> f.getProperties().stream())
			.anyMatch(matcher);

		return collections || structs;
	}
	
	public FullScheme generateScheme(String schemePath) throws IOException {
		InputStream input = getClass().getResourceAsStream(schemePath);

		File file = File.createTempFile("target/test/scheme", new Random().nextInt()+".yaml");

		file.deleteOnExit();

		try (FileOutputStream output = new FileOutputStream(file)) {
			input.transferTo(output);
		}

		return schemeGenerator.generate(file);
	}
	
}
