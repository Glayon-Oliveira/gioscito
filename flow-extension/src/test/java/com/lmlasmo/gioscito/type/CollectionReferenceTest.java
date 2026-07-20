package com.lmlasmo.gioscito.type;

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

import com.lmlasmo.gioscito.AbstractFlowTest;
import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

@TestInstance(Lifecycle.PER_CLASS)
class CollectionReferenceTest extends AbstractFlowTest {

	@Test
	void shouldPersistCollectionWithRelationshipAndGet() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/type/test-collection.yaml");
		
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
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
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/type/test-collection.yaml");
		
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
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
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/type/test-collection.yaml");
		
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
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
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/type/test-collection.yaml");
		
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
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
