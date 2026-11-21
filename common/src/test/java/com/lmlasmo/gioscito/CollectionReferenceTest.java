package com.lmlasmo.gioscito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.data.CRUDService;
import com.lmlasmo.gioscito.core.flow.data.PsCriteria;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.flow.SimpleReactiveSingler.SimpleReactiveBuilder;
import com.lmlasmo.gioscito.tool.ContextTestTool;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

@TestInstance(Lifecycle.PER_CLASS)
class CollectionReferenceTest {
	
	FullSchema schema;
	
	@BeforeAll
	void setup()throws Throwable {
		schema = SchemaTestTool.loadSchema("/schema/type/test-collection.yaml");
	}
	
	@AfterEach
	void down() {
		ContextTestTool.clearRepository();
	}

	@Test
	void shouldPersistCollectionWithRelationshipAndGet() {
		SinglerContextBuilder builder = new SimpleReactiveBuilder();
		
		CollectionSchema referencedCollection = findCollection("referenced");
		CollectionSchema exampleCollection = findCollection("example");
		
		CRUDService referencedService = CRUDService.newInstance(ContextTestTool.CONTEXT, referencedCollection);
		CRUDService exampleService = CRUDService.newInstance(ContextTestTool.CONTEXT, exampleCollection);
		
		Content referenced = referencedService.save(
				new Content(Map.of("field", UUID.randomUUID().toString())),
				builder)
				.get().get();
		
	    String id = referenced.getValue("id").toString();

	    Content example = exampleService.save(
	    		new Content(Map.of("one_to_many", id)),
	    		builder)
		    	.get().get();

	    assertEquals(id, example.getValue("one_to_many"));
	    
	    Content found = exampleService.find(PsQuery.of(PsCriteria.where("one_to_many").eq(id)), builder)
	    		.first()
	    		.get().get();

	    assertEquals(id, found.getValue("one_to_many"));
	}
	
	@Test
	void shouldRejectNonExistingRelationship() {
		SinglerContextBuilder builder = new SimpleReactiveBuilder();
		CollectionSchema collection = findCollection("example");
		
		CRUDService service = CRUDService.newInstance(ContextTestTool.CONTEXT, collection);
		
		assertThrows(RuntimeException.class, () -> {
			try {
				service.save(
						new Content(Map.of("one_to_many", UUID.randomUUID().toString())),
						builder)
						.get().get();
			}catch(Exception e) {
				throw e.getCause() != null ? e.getCause() : e;
			}
		});

		assertThrows(RuntimeException.class, () -> {
			try {
				service.save(
						new Content(Map.of("many_to_many", List.of(UUID.randomUUID().toString()))),
						builder)
						.get().get();
			}catch(Exception e) {
				throw e.getCause() != null ? e.getCause() : e;
			}
		});
	}

	@Test
	void shouldRejectDuplicatedOneToOneRelationship() {
		SinglerContextBuilder builder = new SimpleReactiveBuilder();
		
		CollectionSchema referencedCollection = findCollection("referenced");
		CollectionSchema exampleCollection = findCollection("example");
		
		CRUDService referencedService = CRUDService.newInstance(ContextTestTool.CONTEXT, referencedCollection);
		CRUDService exampleService = CRUDService.newInstance(ContextTestTool.CONTEXT, exampleCollection);;
		
		Content referenced = referencedService.save(
				new Content(Map.of("field", UUID.randomUUID().toString())),
				builder)
				.get().get();
		
		String id = referenced.getValue("id").toString();

		exampleService.save(
				new Content(Map.of("one_to_one", id)),
				builder)
				.get();

		assertThrows(RuntimeException.class, () -> {
			exampleService.save(
					new Content(Map.of("one_to_one", id)),
					builder)
					.get();
		});
	}

	@SuppressWarnings("unchecked")
	@Test
	void shouldPersistManyToManyRelationshipUsingCollectionArray() {
		SinglerContextBuilder builder = new SimpleReactiveBuilder();
		
		CollectionSchema referencedCollection = findCollection("referenced");
		CollectionSchema exampleCollection = findCollection("example");
		
		CRUDService referencedService = CRUDService.newInstance(ContextTestTool.CONTEXT, referencedCollection);
		CRUDService exampleService = CRUDService.newInstance(ContextTestTool.CONTEXT, exampleCollection);;
		
		Content referenced1 = referencedService.save(
				new Content(Map.of("field", UUID.randomUUID().toString())),
				builder)
				.get().get();
		
		Content referenced2 = referencedService.save(
				new Content(Map.of("field", UUID.randomUUID().toString())),
				builder)
				.get().get();

		String id1 = referenced1.getValue("id").toString();
		String id2 = referenced2.getValue("id").toString();

		Map<String, Object> body = new HashMap<>();
		body.put("many_to_many", List.of(id1, id2));

		Content created = exampleService.save(
				new Content(Map.of("many_to_many", List.of(id1, id2))),
				builder)
				.get().get();
				
		List<String> references = (List<String>) created.getValue("many_to_many");

		assertTrue(references.contains(id1));
		assertTrue(references.contains(id2));

		Content found = exampleService.find(PsQuery.of(PsCriteria.where("many_to_many").eq(id1)), builder) 
				.first()
				.get().get();
				
		List<String> ids = (List<String>) found.getValue("many_to_many");

		assertTrue(ids.contains(id1));
		assertTrue(ids.contains(id2));
	}
	
	public CollectionSchema findCollection(String name) {
		return schema.getCollections()
				.stream()
				.filter(c -> c.getName().equals(name))
				.findFirst()
				.orElse(null);
	}

}
