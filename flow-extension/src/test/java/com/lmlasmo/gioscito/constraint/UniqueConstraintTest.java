package com.lmlasmo.gioscito.constraint;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.lmlasmo.gioscito.AbstractFlowTest;
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.scheme.type.StringType;
import com.lmlasmo.gioscito.tool.ContentTestTool;
import com.lmlasmo.gioscito.tool.FlowExecutionTestTool;

@TestInstance(Lifecycle.PER_CLASS)
public class UniqueConstraintTest extends AbstractFlowTest {

	@Test
	void shouldFailOnCreateWithDuplicateUniqueValue() throws IOException {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/constraint/test-unique.yaml");
		
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme);
		
		for(CollectionScheme collection: scheme.getCollections()) {
			Map<String, Object> mapValues = new HashMap<>();
			
			Supplier<Map<String, Object>> generateContent = () -> {
				return ContentTestTool.buildContent(
						collection,
						StringType.class,
						field ->  mapValues.computeIfAbsent(
								field.getName(),
								(key) -> UUID.randomUUID().toString()
								)
						);
			};
			
			assertDoesNotThrow(() -> FlowExecutionTestTool.create(
					collection.getName(),
					generateContent.get(),
					executor
					));
			
			assertThrows(Exception.class, () -> FlowExecutionTestTool.create(
					collection.getName(),
					generateContent.get(),
					executor
					));
		}
	}
	
	@Test
	void shouldCreateWithoutConflit() throws IOException {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/constraint/test-unique.yaml");
		
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme);
		
		for(CollectionScheme collection: scheme.getCollections()) {
			Supplier<Map<String, Object>> generateContent = () -> {
				return ContentTestTool.buildContent(
						collection,
						StringType.class,
						field -> UUID.randomUUID().toString()
						);
			};
			
			assertDoesNotThrow(() -> FlowExecutionTestTool.create(
					collection.getName(),
					generateContent.get(),
					executor
					));
		}
	}
	
}
