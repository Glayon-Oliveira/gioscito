package com.lmlasmo.gioscito.tool;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.Map;
import java.util.function.Function;

import org.junit.jupiter.api.function.Executable;
import org.opentest4j.AssertionFailedError;

import com.lmlasmo.gioscito.core.flow.content.ContentParserException;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.ContentProcessorMap;
import com.lmlasmo.gioscito.core.flow.content.ContentValidationException;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.core.schema.FullSchema;

public class ContentProcessorTestTool {
		
	public static void assertLoadable(String schemaPath, Class<? extends FieldType> targetType,
			Function<FieldSchema, Object> valueProvider) throws IOException {
		
		assertLoadable(schemaPath, targetType, null, valueProvider);
	}

	public static void assertLoadable(String schemaPath, Class<? extends FieldType> targetType,
			Class<? extends Throwable> th, Function<FieldSchema, Object> valueProvider) throws IOException {

		FullSchema fullSchema = SchemaTestTool.loadSchema(schemaPath);

		ContentProcessorMap processorMap = ContentTestTool.generator().generate(fullSchema);
		
		Executable exec = () -> {
			for (CollectionSchema collection : fullSchema.getCollections()) {
				Map<String, Object> content = ContentTestTool.buildContent(collection, targetType, valueProvider);
				
				process(processorMap, collection, content);
			}
		};
		
		try {
			if (th != null) {
				assertThrows(th, exec);
			} else {
				assertDoesNotThrow(exec);
			}
		} catch (AssertionFailedError e) {
			if(e.getCause() instanceof ContentParserException ce) {
				StringBuilder messageBuilder = new StringBuilder();

				ce.getFieldsErrors().forEach((k, ers) -> {
					messageBuilder.append("\nName: ").append(k).append("\n");

					ers.forEach(er -> {
						messageBuilder.append("\tField: ").append(er.getField()).append("\n");
						messageBuilder.append("\tError: ").append(er.getMessage()).append("\n");
					});
				});

				throw new RuntimeException(messageBuilder.toString());
			}else if(e.getCause() instanceof ContentValidationException ce) {
				StringBuilder messageBuilder = new StringBuilder();

				ce.getFailedResults().forEach(r -> {
					r.getErrors().forEach(er -> {
						messageBuilder.append("\tField: ").append(er.getName()).append("\n");
						messageBuilder.append("\tError: ").append(er.getMessage()).append("\n");
					});
				});

				throw new RuntimeException(messageBuilder.toString());
			}
			
			throw e;
		}
	}

	public static void process(ContentProcessorMap processorMap, CollectionSchema collection, Map<String, Object> content) {
		processorMap.get(collection.getName()).process(new Content(content));
	}

}