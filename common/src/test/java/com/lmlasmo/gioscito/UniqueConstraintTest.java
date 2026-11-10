package com.lmlasmo.gioscito;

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

import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.schema.type.StringType;
import com.lmlasmo.gioscito.tool.ContentTestTool;
import com.lmlasmo.gioscito.tool.FlowExecutionTestTool;
import com.lmlasmo.gioscito.tool.FlowTestTool;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

@TestInstance(Lifecycle.PER_CLASS)
public class UniqueConstraintTest {

	@Test
	void shouldFailOnCreateWithDuplicateUniqueValue() throws IOException {
		FullSchema schema = SchemaTestTool.loadSchema("/schema/constraint/test-unique.yaml");
		
		CollectionOperationExecutorMap executor = FlowTestTool.executorMap(schema);
		
		for(CollectionSchema collection: schema.getCollections()) {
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
		FullSchema schema = SchemaTestTool.loadSchema("/schema/constraint/test-unique.yaml");
		
		CollectionOperationExecutorMap executor = FlowTestTool.executorMap(schema);
		
		for(CollectionSchema collection: schema.getCollections()) {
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
