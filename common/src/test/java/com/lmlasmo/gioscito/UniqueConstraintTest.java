package com.lmlasmo.gioscito;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.data.CRUDService;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.flow.SimpleReactiveSingler.SimpleReactiveBuilder;
import com.lmlasmo.gioscito.tool.ContextTestTool;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

@TestInstance(Lifecycle.PER_CLASS)
public class UniqueConstraintTest {

	FullSchema schema;
	
	@BeforeAll
	void setup() throws Throwable {
		schema = SchemaTestTool.loadSchema("/schema/constraint/test-unique.yaml");
	}
	
	@AfterEach
	void down() {
		ContextTestTool.clearRepository();
	}
	
	@Test
	void shouldFailOnCreateWithDuplicateUniqueValue() throws IOException {
		SinglerContextBuilder builder = new SimpleReactiveBuilder();
		
		CollectionSchema collection = findCollection("test1");
		
		CRUDService service = CRUDService.newInstance(ContextTestTool.CONTEXT, collection);
		
		service.save(
				new Content(Map.of("unique", "#1")),
				builder)
				.get();
		
		assertThrows(Exception.class, () -> {
			service.save(
					new Content(Map.of("unique", "#1")),
					builder)
					.get();
		});
	}
	
	@Test
	void shouldCreateWithoutConflit() throws IOException {
		SinglerContextBuilder builder = new SimpleReactiveBuilder();
		
		CollectionSchema collection = findCollection("test1");
		
		CRUDService service = CRUDService.newInstance(ContextTestTool.CONTEXT, collection);
		
		service.save(
				new Content(Map.of("unique", "#1")),
				builder)
				.get();
		
		assertDoesNotThrow(() -> {
			service.save(
					new Content(Map.of("unique", "#2")),
					builder)
					.get();
		});
	}
	
	public CollectionSchema findCollection(String name) {
		return schema.getCollections()
				.stream()
				.filter(c -> c.getName().equals(name))
				.findFirst()
				.orElse(null);
	}
	
}
