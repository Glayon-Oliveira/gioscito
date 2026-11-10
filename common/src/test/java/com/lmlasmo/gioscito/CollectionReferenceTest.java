package com.lmlasmo.gioscito;

import static com.lmlasmo.gioscito.tool.FlowExecutionTestTool.create;
import static com.lmlasmo.gioscito.tool.FlowExecutionTestTool.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.tool.FlowTestTool;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

@TestInstance(Lifecycle.PER_CLASS)
class CollectionReferenceTest {

	@Test
	void shouldPersistCollectionWithRelationshipAndGet() throws Throwable {
		FullSchema schema = SchemaTestTool.loadSchema("/schema/type/test-collection.yaml");
		
		CollectionOperationExecutorMap executor = FlowTestTool.executorMap(schema);
		
		Content referenced = create(
				"referenced",
				Map.of("field", UUID.randomUUID().toString()),
				executor);
		
	    String id = referenced.getValue("id").toString();

	    Content created = create(
	    		"example",
	    		Map.of("one_to_many", id),
	    		executor);

	    assertEquals(id, created.getValue("one_to_many"));
	    
	    Content found = find(
	    		"example",
	    		Map.of("one_to_many.eq", id),
	    		executor)
	    		.get(0);

	    assertEquals(id, found.getValue("one_to_many"));
	}
	
	@Test
	void shouldRejectNonExistingRelationship() throws Throwable {
		FullSchema schema = SchemaTestTool.loadSchema("/schema/type/test-collection.yaml");
		
		CollectionOperationExecutorMap executor = FlowTestTool.executorMap(schema);
		
		assertThrows(RuntimeException.class, () -> {
			create(
				"example",
				Map.of("one_to_many", UUID.randomUUID().toString()),
				executor);
		});

		assertThrows(RuntimeException.class, () -> {
			create(
				"example",
				Map.of("many_to_many", List.of(UUID.randomUUID().toString())),
				executor);
		});
	}

	@Test
	void shouldRejectDuplicatedOneToOneRelationship() throws Throwable {
		FullSchema schema = SchemaTestTool.loadSchema("/schema/type/test-collection.yaml");
		
		CollectionOperationExecutorMap executor = FlowTestTool.executorMap(schema);
		
		Content referenced = create(
				"referenced",
				Map.of("field", UUID.randomUUID().toString()),
				executor);
		
		String id = referenced.getValue("id").toString();

		Map<String, Object> body = new HashMap<>();
		body.put("one_to_one", id);

		create("example", body, executor);

		assertThrows(RuntimeException.class, () -> {
			create("example", body, executor);
		});
	}

	@SuppressWarnings("unchecked")
	@Test
	void shouldPersistManyToManyRelationshipUsingCollectionArray() throws Throwable {
		FullSchema schema = SchemaTestTool.loadSchema("/schema/type/test-collection.yaml");
		
		CollectionOperationExecutorMap executor = FlowTestTool.executorMap(schema);
		
		Content referenced1 = create(
				"referenced",
				Map.of("field", UUID.randomUUID().toString()),
				executor);
		
		Content referenced2 = create(
				"referenced",
				Map.of("field", UUID.randomUUID().toString()),
				executor);

		String id1 = referenced1.getValue("id").toString();
		String id2 = referenced2.getValue("id").toString();

		Map<String, Object> body = new HashMap<>();
		body.put("many_to_many", List.of(id1, id2));

		Content created = create("example", body, executor);
		
		List<String> references = (List<String>) created.getValue("many_to_many");

		assertTrue(references.contains(id1));
		assertTrue(references.contains(id2));

		Content found = find(
				"example",
				Map.of("many_to_many.eq", id1),
				executor)
				.get(0);

		List<String> ids = (List<String>) found.getValue("many_to_many");

		assertTrue(ids.contains(id1));
		assertTrue(ids.contains(id2));
	}

}
