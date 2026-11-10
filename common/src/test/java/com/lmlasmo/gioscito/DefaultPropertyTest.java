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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.lmlasmo.gioscito.core.flow.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.compiler.CollectionContentProcessorGenerator;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FieldProperty;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.compiler.SchemaGenerator;
import com.lmlasmo.gioscito.schema.property.DefaultProperty;
import com.lmlasmo.gioscito.schema.type.StringType;
import com.lmlasmo.gioscito.tool.ContentTestTool;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

@TestInstance(Lifecycle.PER_CLASS)
public class DefaultPropertyTest {
	
	private SchemaGenerator schemaGenerator = SchemaTestTool.generator(SchemaTestTool.yaml());
	private CollectionContentProcessorGenerator contentProcessorGenerator = ContentTestTool.generator();
	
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
