package com.lmlasmo.gioscito.property;

import static com.lmlasmo.gioscito.tool.FlowExecutionTestTool.create;
import static com.lmlasmo.gioscito.tool.FlowExecutionTestTool.get;
import static com.lmlasmo.gioscito.tool.FlowExecutionTestTool.update;
import static org.assertj.core.api.Assertions.assertThatCollection;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.lmlasmo.gioscito.AbstractFlowTest;
import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.flow.crud.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.IndexUnsetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.crud.update.UnsetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.crud.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.crud.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.ValueUnsetterElement;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

@TestInstance(Lifecycle.PER_CLASS)
public class SnapshotPropertyTest extends AbstractFlowTest {

	@Test
	@SuppressWarnings("unchecked")
	void shouldPopulateSnapshotFieldsInCreate() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-snapshot.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
		Content user = create(
				"users",
				Map.of(
					"username", "john",
					"profile", Map.of(
						"bio", "developer",
						"age", 30
						)
					),
				executor);
		
		Content post = create("posts", Map.of("author", user.getValue("id")), executor);

		assertEquals("john", post.getValue("username"));

		Map<String, Object> author = (Map<String, Object>) post.getValue("author_profile");
		
		assertEquals("developer", author.get("bio"));
		assertEquals(30, author.get("age"));
	}

	@RepeatedTest(2)
	@SuppressWarnings("unchecked")
	void shouldPopulateNullWhenSnapshotPathCannotBeResolved(RepetitionInfo info) throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-snapshot.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
	    Map<String, Object> profile = new HashMap<>();
		profile.put("bio", null);
	    
	    Map<String, Object> body = switch (info.getCurrentRepetition()) {
			case 1 -> Map.of("username", "john");
			case 2 -> Map.of("username", "john", "profile", profile);
			default ->
				throw new IllegalArgumentException("Unexpected value: " + info.getCurrentRepetition());
			};
	    
		Content user = create("users", body, executor);
		Content post = create("posts", Map.of("author", user.getValue("id")), executor);

		Map<String, Object> author = (Map<String, Object>) post.getValue("author_profile");

		assertTrue(author.containsKey("bio"));
		assertTrue(author.containsKey("age"));

		assertNull(author.get("bio"));
		assertNull(author.get("age"));
	}

	@Test
	void shouldNotRecalculateSnapshotAfterSourceUpdate() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-snapshot.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
		Content user = create("users", Map.of("username", "john"), executor);
		Content post = create("posts", Map.of("author", user.getValue("id")), executor);
		
		SetterUpdateContent setterUpdate = new SetterUpdateContent(
				Map.of(
					"username",
					new ValueSetterElement<>("mary")
					)
				);

		update("users", user.getValue("id").toString(), new UpdateContent(setterUpdate), executor);

		Content found = get("posts", post.getValue("id").toString(), executor);

		assertEquals("john", found.getValue("username"));
	}
	//
	@Test
	@SuppressWarnings("unchecked")
	void shouldPopulateSnapshotArrayFieldsOnCreate() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-snapshot.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
	    Content user1 = create(
				"users",
				Map.of(
					"username", "john",
					"profile", Map.of(
						"bio", "developer",
						"age", 30 
						)
					),
				executor);
		
		Content user2 = create(
				"users",
				Map.of(
					"username", "carter",
					"profile", Map.of(
						"bio", "mail carrier",
						"age", 24 
						)
					),
				executor
				);
		
		Content post = create(
				"posts",
				Map.of(
					"colaboration", List.of(
							user1.getValue("id"),
							user2.getValue("id")
							)
					),
				executor);
		
		Collection<Object> colaborators = (Collection<Object>) post.getValue("colaborators");
		
		assertThatCollection(colaborators)
		.hasSize(2)
		.contains(
			Map.of(
				"username", "john",
				"profile", Map.of(
					"bio", "developer",
					"age", 30
					)
				),
			Map.of(
				"username", "carter",
				"profile", Map.of(
					"bio", "mail carrier",
					"age", 24
					)
				)
			);
	}
	
	@Test
	@SuppressWarnings("unchecked")
	void shouldPopulateNullItemsWhenIdIsNull() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-snapshot.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
	    List<String> ids = new ArrayList<>();
	    ids.add(null);
	    ids.add(null);
	    
		Content post = create("posts", Map.of("colaboration", ids), executor);
		
		Collection<Object> colaborators = (Collection<Object>) post.getValue("colaborators");
		
		assertThatCollection(colaborators)
		.hasSize(2)
		.containsOnlyNulls();
	}
	
	@RepeatedTest(2)
	@SuppressWarnings("unchecked")
	void shouldPopulateNullOnItemWhenSnapshotPathCannotBeResolved(RepetitionInfo info) throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-snapshot.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
	    Map<String, Object> body = null;
	    
	    switch (info.getCurrentRepetition()){
			case 1: {
				body = Map.of("username", "john");
				break;
			}
			case 2: {
				Map<String, Object> profile = new HashMap<>();
				profile.put("bio", null);
				
				body = Map.of(
						"username", "john",
						"profile", profile
						);
				break;
			}
			default:
				throw new IllegalArgumentException("Unexpected value: " + info.getCurrentRepetition());
		}
	    
		Content user = create("users", body, executor);
		Content post = create("posts", Map.of("colaboration", List.of(user.getValue("id"))), executor);

		Collection<Object> colaborators = (Collection<Object>) post.getValue("colaborators");

		assertThatCollection(colaborators)
		.hasSize(1)
		.allSatisfy(i -> {
			Map<String, Object> profile = (Map<String, Object>) i;
			
			assertNull(profile.get("bio"));
			assertNull(profile.get("age"));
		});
	}
	
	@SuppressWarnings("unchecked")
	@Test
	void shouldUpdateSnapshotWhenIdChanges() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-snapshot.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
		Content user1 = create(
				"users",
				Map.of(
					"username", "john",
					"profile", Map.of(
						"bio", "developer",
						"age", 30 
						)
					),
				executor);
		
		Content user2 = create(
				"users",
				Map.of(
					"username", "carter",
					"profile", Map.of(
						"bio", "mail carrier",
						"age", 24 
						)
					),
				executor
				);
		
		Content post = create("posts", Map.of("author", user1.getValue("id")), executor);
		
		SetterUpdateContent setterUpdate = new SetterUpdateContent(
				Map.of(
					"author",
					new ValueSetterElement<>(user2.getValue("id"))
					)
				);

		update("posts", post.getValue("id").toString(), new UpdateContent(setterUpdate), executor);

		Content found = get("posts", post.getValue("id").toString(), executor);
		
		Map<String, Object> author = (Map<String, Object>) found.getValue("author_profile");

		assertEquals("carter", found.getValue("username"));
		assertEquals("mail carrier", author.get("bio"));
		assertEquals(24, author.get("age"));
	}
	
	@Test
	void shouldUpdateSnapshotsWithNullWhenIdIsNull() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-snapshot.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
		Content user = create("users", Map.of("username", "john"), executor);
		Content post = create("posts", Map.of("author", user.getValue("id")), executor);
		
		SetterUpdateContent setterUpdate = new SetterUpdateContent(
				Map.of(
					"author",
					new ValueSetterElement<>(null)
					)
				);

		update("posts", post.getValue("id").toString(), new UpdateContent(setterUpdate), executor);

		Content found = get("posts", post.getValue("id").toString(), executor);

		assertTrue(found.getKeys().contains("username"));
		assertTrue(found.getKeys().contains("author_profile"));
		assertNull(found.getValue("username"));
		assertNull(found.getValue("author_profile"));
	}
	//
	@Test
	@SuppressWarnings("unchecked")
	void shouldUpdateSnapshotFieldsWhenReplacingIds() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-snapshot.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
	    Content user1 = create("users", userBody("john", "developer", 30), executor);
		Content user2 = create("users", userBody("carter", "mail carrier", 24), executor);
		Content user3 = create("users", userBody("kan", "teacher", 89), executor);
		
		Content post = create(
				"posts",
				Map.of(
					"colaboration", List.of(
							user1.getValue("id"),
							user2.getValue("id")
							)
					),
				executor);
		
		SetterUpdateContent setterUpdate = new SetterUpdateContent(
				Map.of(
					"colaboration",
					new ArraySetterElement(List.of(
						new ValueSetterElement<>(user2.getValue("id")),
						new ValueSetterElement<>(user1.getValue("id")),
						new ValueSetterElement<>(user3.getValue("id"))
						))
					)
				);

		update("posts", post.getValue("id").toString(), new UpdateContent(setterUpdate), executor);
		
		Content found = get("posts", post.getValue("id").toString(), executor);
		
		Collection<Object> colaborators = (Collection<Object>) found.getValue("colaborators");
		
		assertThatCollection(colaborators)
		.hasSize(3)
		.contains(
			Map.of(
				"username", "carter",
				"profile", Map.of(
					"bio", "mail carrier",
					"age", 24
					)
				),
			Map.of(
				"username", "john",
				"profile", Map.of(
					"bio", "developer",
					"age", 30
					)
				),
			
			Map.of(
				"username", "kan",
				"profile", Map.of(
					"bio", "teacher",
					"age", 89
					)
				)
			);
	}
	
	@Test
	@SuppressWarnings("unchecked")
	void shouldUpdateSnapshotFieldsWhenSetIdInIndex() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-snapshot.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
	    Content user1 = create("users", userBody("john", "developer", 30), executor);
		Content user2 = create("users", userBody("carter", "mail carrier", 24), executor);
		Content user3 = create("users", userBody("kan", "teacher", 89), executor);
		
		Content post = create(
				"posts",
				Map.of(
					"colaboration", List.of(
							user1.getValue("id"),
							user2.getValue("id")
							)
					),
				executor);
		
		SetterUpdateContent setterUpdate = new SetterUpdateContent(
				Map.of(
					"colaboration",
					new IndexSetterElement(1, new ValueSetterElement<>(user3.getValue("id")))
					)
				);

		update("posts", post.getValue("id").toString(), new UpdateContent(setterUpdate), executor);
		
		Content found = get("posts", post.getValue("id").toString(), executor);
		
		Collection<Object> colaborators = (Collection<Object>) found.getValue("colaborators");
		
		assertThatCollection(colaborators)
		.hasSize(2)
		.element(1)
		.satisfies(i -> {
			Map<String, Object> itemMap = (Map<String, Object>) i;
			Map<String, Object> profile = (Map<String, Object>) itemMap.get("profile");
			
			assertEquals("kan", itemMap.get("username"));
			assertEquals("teacher", profile.get("bio"));
			assertEquals(89, profile.get("age"));
		});
	}
	
	@Test
	@SuppressWarnings("unchecked")
	void shouldUpdateSnapshotFieldsWhenAppendId() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-snapshot.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
	    Content user1 = create("users", userBody("john", "developer", 30), executor);
		Content user2 = create("users", userBody("carter", "mail carrier", 24), executor);
		Content user3 = create("users", userBody("kan", "teacher", 89), executor);
		
		Content post = create(
				"posts",
				Map.of(
					"colaboration", List.of(
							user1.getValue("id"),
							user2.getValue("id")
							)
					),
				executor);
		
		SetterUpdateContent setterUpdate = new SetterUpdateContent(
				Map.of(
					"colaboration",
					new AppendSetterElement(new ValueSetterElement<>(user3.getValue("id")))
					)
				);

		update("posts", post.getValue("id").toString(), new UpdateContent(setterUpdate), executor);
		
		Content found = get("posts", post.getValue("id").toString(), executor);
		
		Collection<Object> colaborators = (Collection<Object>) found.getValue("colaborators");
		
		assertThatCollection(colaborators)
		.hasSize(3)
		.element(2)
		.satisfies(i -> {
			Map<String, Object> itemMap = (Map<String, Object>) i;
			Map<String, Object> profile = (Map<String, Object>) itemMap.get("profile");
			
			assertEquals("kan", itemMap.get("username"));
			assertEquals("teacher", profile.get("bio"));
			assertEquals(89, profile.get("age"));
		});
	}
	
	@Test
	void shouldRemoveSnapshotsWhenUnsetId() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-snapshot.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
		Content user = create("users", Map.of("username", "john"), executor);
		Content post = create("posts", Map.of("author", user.getValue("id")), executor);
		
		UnsetterUpdateContent unsetterUpdate = new UnsetterUpdateContent(
				Map.of(
					"author",
					new ValueUnsetterElement()
					)
				);

		update("posts", post.getValue("id").toString(), new UpdateContent(unsetterUpdate), executor);

		Content found = get("posts", post.getValue("id").toString(), executor);

		assertThatCollection(found.getKeys())
		.doesNotContain("username")
		.doesNotContain("author_profile");
	}
	//
	
	@SuppressWarnings("unchecked")
	@Test
	void shouldRemoveSnapshotItemWhenUnsetIdInIndex() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-snapshot.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
		Content user = create("users", Map.of("username", "john"), executor);
		Content post = create("posts", Map.of("colaboration", List.of(user.getValue("id"))), executor);
		
		UnsetterUpdateContent unsetterUpdate = new UnsetterUpdateContent(
				Map.of(
					"colaboration",
					new IndexUnsetterElement(0, new ValueUnsetterElement())
					)
				);

		update("posts", post.getValue("id").toString(), new UpdateContent(unsetterUpdate), executor);

		Content found = get("posts", post.getValue("id").toString(), executor);
		
		Collection<Object> colaborators = (Collection<Object>) found.getValue("colaborators");
		
		assertThatCollection(colaborators)
		.isEmpty();
	}
	
	
	Map<String, Object> userBody(String username, String bio, int age) {
		Map<String, Object> profile = new HashMap<>();
		profile.put("bio", bio);
		profile.put("age", age);
		
		Map<String, Object> body = new HashMap<>();
		body.put("username", username);
		body.put("profile", profile);
		
		return body;
	}
	
}
