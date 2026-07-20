package com.lmlasmo.gioscito.tool;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.Map;
import java.util.function.Function;

import org.junit.jupiter.api.function.Executable;
import org.opentest4j.AssertionFailedError;

import com.lmlasmo.gioscito.core.content.CollectionContentParserException;
import com.lmlasmo.gioscito.core.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.content.CollectionContentValidationException;
import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

public class ContentProcessorTestTool {
		
	public static void assertLoadable(String schemePath, Class<? extends FieldType> targetType,
			Function<FieldScheme, Object> valueProvider) throws IOException {
		
		assertLoadable(schemePath, targetType, null, valueProvider);
	}

	public static void assertLoadable(String schemePath, Class<? extends FieldType> targetType,
			Class<? extends Throwable> th, Function<FieldScheme, Object> valueProvider) throws IOException {

		FullScheme fullScheme = new SchemeTestTool().loadScheme(schemePath);

		CollectionContentProcessorMap processorMap = new ContentTestTool().generator().generate(fullScheme);
		
		Executable exec = () -> {
			for (CollectionScheme collection : fullScheme.getCollections()) {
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
			if(e.getCause() instanceof CollectionContentParserException ce) {
				StringBuilder messageBuilder = new StringBuilder();

				ce.getFieldsErrors().forEach((k, ers) -> {
					messageBuilder.append("\nName: ").append(k).append("\n");

					ers.forEach(er -> {
						messageBuilder.append("\tField: ").append(er.getField()).append("\n");
						messageBuilder.append("\tError: ").append(er.getMessage()).append("\n");
					});
				});

				throw new RuntimeException(messageBuilder.toString());
			}else if(e.getCause() instanceof CollectionContentValidationException ce) {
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

	public static void process(CollectionContentProcessorMap processorMap, CollectionScheme collection, Map<String, Object> content) {
		processorMap.get(collection.getName()).process(new Content(content));
	}

}