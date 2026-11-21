package com.lmlasmo.gioscito;

import static org.assertj.core.api.Assertions.assertThatCollection;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.IndexUnsetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.UnsetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueUnsetterElement;
import com.lmlasmo.gioscito.core.flow.data.CRUDService;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.flow.SimpleReactiveSingler.SimpleReactiveBuilder;
import com.lmlasmo.gioscito.tool.ContextTestTool;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

@TestInstance(Lifecycle.PER_CLASS)
public class SnapshotPropertyTest {
	
	FullSchema schema;
	
	@BeforeAll
	void setup() throws Throwable {
		schema = SchemaTestTool.loadSchema("/schema/property/test-snapshot.yaml");
	}
	
	@AfterEach
	void down() {
		ContextTestTool.clearRepository();
	}

	@Test
	@SuppressWarnings("unchecked")
	void shouldPopulateSnapshotFieldsInCreate() {
		SimpleReactiveBuilder builder = new SimpleReactiveBuilder();
		CollectionSchema userCollection = findCollection("users");
		CollectionSchema postCollection = findCollection("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
		
		Content user = new Content(Map.of(
					"username", "john",
					"profile", Map.of(
						"bio", "developer",
						"age", 30
						)
					));
		
		user = userService.save(user, builder)
				.get().get();
		
		Content post = postService.save(new Content(Map.of("author", user.getValue("id"))), builder) 
				.get().get();			

		assertEquals("john", post.getValue("username"));

		Map<String, Object> author = (Map<String, Object>) post.getValue("author_profile");
		
		assertEquals("developer", author.get("bio"));
		assertEquals(30, author.get("age"));
	}

	@RepeatedTest(2)
	@SuppressWarnings("unchecked")
	void shouldPopulateNullWhenSnapshotPathCannotBeResolved(RepetitionInfo info) {
		SimpleReactiveBuilder builder = new SimpleReactiveBuilder();
		CollectionSchema userCollection = findCollection("users");
		CollectionSchema postCollection = findCollection("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
	    
	    Map<String, Object> profile = new HashMap<>();
		profile.put("bio", null);
	    
	    Map<String, Object> body = switch (info.getCurrentRepetition()) {
			case 1 -> Map.of("username", "john");
			case 2 -> Map.of("username", "john", "profile", profile);
			default ->
				throw new IllegalArgumentException("Unexpected value: " + info.getCurrentRepetition());
			};
	    
		Content user = userService.save(new Content(body), builder)
				.get().get();
		
		Content post = postService.save(new Content(Map.of("author", user.getValue("id"))), builder)
				.get().get();
		
		Map<String, Object> author = (Map<String, Object>) post.getValue("author_profile");

		assertTrue(author.containsKey("bio"));
		assertTrue(author.containsKey("age"));

		assertNull(author.get("bio"));
		assertNull(author.get("age"));
	}

	@Test
	void shouldNotRecalculateSnapshotAfterSourceUpdate() {
		SimpleReactiveBuilder builder = new SimpleReactiveBuilder();
		CollectionSchema userCollection = findCollection("users");
		CollectionSchema postCollection = findCollection("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
	    
		Content user = userService.save(new Content(Map.of("username", "john")), builder)
				.get().get();
				
		Content post = postService.save(new Content(Map.of("author", user.getValue("id"))), builder)
				.get().get();
		
		SetterUpdateContent setterUpdate = new SetterUpdateContent(
				Map.of(
					"username",
					new ValueSetterElement<>("mary")
					)
				);
		
		userService.updateById(user.getValue("id").toString(), new UpdateContent(setterUpdate), builder)
			.get();
		
		Content found = postService.findById(post.getValue("id").toString(), builder)
				.get().get();
		
		assertEquals("john", found.getValue("username"));
	}
	
	@Test
	@SuppressWarnings("unchecked")
	void shouldPopulateSnapshotArrayFieldsOnCreate() {
		SimpleReactiveBuilder builder = new SimpleReactiveBuilder();
		CollectionSchema userCollection = findCollection("users");
		CollectionSchema postCollection = findCollection("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
	    
	    Content user1 = new Content(Map.of(
				"username", "john",
				"profile", Map.of(
					"bio", "developer",
					"age", 30 
					)
				));
	    
	    user1 = userService.save(user1, builder).get().get();
	    
		Content user2 = new Content(Map.of(
					"username", "carter",
					"profile", Map.of(
						"bio", "mail carrier",
						"age", 24 
						)
					)); 
				
		user2 = userService.save(user2, builder)
				.get().get();
		
		Content post = new Content(Map.of(
					"colaboration", List.of(
							user1.getValue("id"),
							user2.getValue("id")
							)
					));
		
		post = postService.save(post, builder).get().get();
		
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
	void shouldPopulateNullItemsWhenIdIsNull() {
		SimpleReactiveBuilder builder = new SimpleReactiveBuilder();
		CollectionSchema collection = findCollection("posts");
		
		CRUDService service = CRUDService.newInstance(ContextTestTool.CONTEXT, collection);
	    
	    List<String> ids = new ArrayList<>();
	    ids.add(null);
	    ids.add(null);
	    
		Content post = service.save(new Content(Map.of("colaboration", ids)), builder)
				.get().get();
				
		Collection<Object> colaborators = (Collection<Object>) post.getValue("colaborators");
		
		assertThatCollection(colaborators)
		.hasSize(2)
		.containsOnlyNulls();
	}
	
	@RepeatedTest(2)
	@SuppressWarnings("unchecked")
	void shouldPopulateNullOnItemWhenSnapshotPathCannotBeResolved(RepetitionInfo info) {
		SimpleReactiveBuilder builder = new SimpleReactiveBuilder();
		CollectionSchema userCollection = findCollection("users");
		CollectionSchema postCollection = findCollection("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
	    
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
	    
		Content user = userService.save(new Content(body), builder)
				.get().get();
		
		Content post = postService.save(new Content(Map.of("colaboration", List.of(user.getValue("id")))), builder)
				.get().get();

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
	void shouldUpdateSnapshotWhenIdChanges() {
		SimpleReactiveBuilder builder = new SimpleReactiveBuilder();
		CollectionSchema userCollection = findCollection("users");
		CollectionSchema postCollection = findCollection("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
	    
		Content user1 = new Content(Map.of(
					"username", "john",
					"profile", Map.of(
						"bio", "developer",
						"age", 30 
						)
					));
		
		user1 = userService.save(user1, builder).get().get();
		
		Content user2 = new Content(Map.of(
					"username", "carter",
					"profile", Map.of(
						"bio", "mail carrier",
						"age", 24 
						)
					));
		
		user2 = userService.save(user2, builder).get().get();
		
		Content post = postService.save(new Content(Map.of("author", user1.getValue("id"))), builder)
				.get().get();				
		
		SetterUpdateContent setterUpdate = new SetterUpdateContent(
				Map.of(
					"author",
					new ValueSetterElement<>(user2.getValue("id"))
					)
				);
		
		postService.updateById(post.getValue("id").toString(), new UpdateContent(setterUpdate), builder).get();
 
		Content found = postService.findById(post.getValue("id").toString(), builder)
				.get().get();			
		
		Map<String, Object> author = (Map<String, Object>) found.getValue("author_profile");

		assertEquals("carter", found.getValue("username"));
		assertEquals("mail carrier", author.get("bio"));
		assertEquals(24, author.get("age"));
	}
	
	@Test
	void shouldUpdateSnapshotsWithNullWhenIdIsNull() {
		SimpleReactiveBuilder builder = new SimpleReactiveBuilder();
		CollectionSchema userCollection = findCollection("users");
		CollectionSchema postCollection = findCollection("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
	    
		Content user = userService.save(new Content(Map.of("username", "john")), builder)
				.get().get();
		
		Content post = postService.save(new Content(Map.of("author", user.getValue("id"))), builder)
				.get().get();
		
		SetterUpdateContent setterUpdate = new SetterUpdateContent(
				Map.of(
					"author",
					new ValueSetterElement<>(null)
					)
				);

		postService.updateById(post.getValue("id").toString(), new UpdateContent(setterUpdate), builder).get();

		Content found = postService.findById(post.getValue("id").toString(), builder)
				.get().get();

		assertTrue(found.getKeys().contains("username"));
		assertTrue(found.getKeys().contains("author_profile"));
		assertNull(found.getValue("username"));
		assertNull(found.getValue("author_profile"));
	}
	
	@Test
	@SuppressWarnings("unchecked")
	void shouldUpdateSnapshotFieldsWhenReplacingIds() {
		SimpleReactiveBuilder builder = new SimpleReactiveBuilder();
		CollectionSchema userCollection = findCollection("users");
		CollectionSchema postCollection = findCollection("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
	    
	    Content user1 = userService.save(new Content(userBody("john", "developer", 30)), builder)
	    		.get().get();
	    		
		Content user2 = userService.save(new Content(userBody("carter", "mail carrier", 24)), builder)
				.get().get();
		
		Content user3 = userService.save(new Content(userBody("kan", "teacher", 89)), builder)
				.get().get();
		
		Content post = new Content(Map.of(
					"colaboration", List.of(
							user1.getValue("id"),
							user2.getValue("id")
							)
					));
		
		post = postService.save(post, builder)
				.get().get();
				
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

		postService.updateById(post.getValue("id").toString(), new UpdateContent(setterUpdate), builder).get();
		
		Content found = postService.findById(post.getValue("id").toString(), builder)
				.get().get();
		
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
	void shouldUpdateSnapshotFieldsWhenSetIdInIndex() {
		SimpleReactiveBuilder builder = new SimpleReactiveBuilder();
		CollectionSchema userCollection = findCollection("users");
		CollectionSchema postCollection = findCollection("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
	    
		Content user1 = userService.save(new Content(userBody("john", "developer", 30)), builder)
	    		.get().get();
	    		
		Content user2 = userService.save(new Content(userBody("carter", "mail carrier", 24)), builder)
				.get().get();
		
		Content user3 = userService.save(new Content(userBody("kan", "teacher", 89)), builder)
				.get().get();
		
		Content post = new Content(Map.of(
					"colaboration", List.of(
							user1.getValue("id"),
							user2.getValue("id")
							)
					));
		
		post = postService.save(post, builder).get().get();
				
		SetterUpdateContent setterUpdate = new SetterUpdateContent(
				Map.of(
					"colaboration",
					new IndexSetterElement(1, new ValueSetterElement<>(user3.getValue("id")))
					)
				);
		
		postService.updateById(post.getValue("id").toString(), new UpdateContent(setterUpdate), builder).get();

		Content found = postService.findById(post.getValue("id").toString(), builder)
				.get().get();
		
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
	void shouldUpdateSnapshotFieldsWhenAppendId() {
		SimpleReactiveBuilder builder = new SimpleReactiveBuilder();
		CollectionSchema userCollection = findCollection("users");
		CollectionSchema postCollection = findCollection("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
	    
		Content user1 = userService.save(new Content(userBody("john", "developer", 30)), builder)
	    		.get().get();
	    		
		Content user2 = userService.save(new Content(userBody("carter", "mail carrier", 24)), builder)
				.get().get();
		
		Content user3 = userService.save(new Content(userBody("kan", "teacher", 89)), builder)
				.get().get();
		
		Content post = new Content(Map.of(
					"colaboration", List.of(
							user1.getValue("id"),
							user2.getValue("id")
							)
					));
		
		post = postService.save(post, builder).get().get();
		
		SetterUpdateContent setterUpdate = new SetterUpdateContent(
				Map.of(
					"colaboration",
					new AppendSetterElement(new ValueSetterElement<>(user3.getValue("id")))
					)
				);

		postService.updateById(post.getValue("id").toString(), new UpdateContent(setterUpdate), builder).get();

		Content found = postService.findById(post.getValue("id").toString(), builder)
				.get().get();
		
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
	void shouldRemoveSnapshotsWhenUnsetId() {
		SimpleReactiveBuilder builder = new SimpleReactiveBuilder();
		CollectionSchema userCollection = findCollection("users");
		CollectionSchema postCollection = findCollection("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
	    
		Content user = userService.save(new Content(Map.of("username", "john")), builder)
				.get().get();
				
		Content post = postService.save(new Content(Map.of("author", user.getValue("id"))), builder)
				.get().get();
		
		UnsetterUpdateContent unsetterUpdate = new UnsetterUpdateContent(
				Map.of(
					"author",
					new ValueUnsetterElement()
					)
				);

		postService.updateById(post.getValue("id").toString(), new UpdateContent(unsetterUpdate), builder).get();

		Content found = postService.findById(post.getValue("id").toString(), builder)
				.get().get();

		assertThatCollection(found.getKeys())
		.doesNotContain("username")
		.doesNotContain("author_profile");
	}
	
	@SuppressWarnings("unchecked")
	@Test
	void shouldRemoveSnapshotItemWhenUnsetIdInIndex() {
		SimpleReactiveBuilder builder = new SimpleReactiveBuilder();
		CollectionSchema userCollection = findCollection("users");
		CollectionSchema postCollection = findCollection("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
	    
		Content user = userService.save(new Content(Map.of("username", "john")), builder)
				.get().get();
				
		Content post = postService.save(new Content(Map.of("colaboration", List.of(user.getValue("id")))), builder)
				.get().get();
	    
		UnsetterUpdateContent unsetterUpdate = new UnsetterUpdateContent(
				Map.of(
					"colaboration",
					new IndexUnsetterElement(0, new ValueUnsetterElement())
					)
				);

		postService.updateById(post.getValue("id").toString(), new UpdateContent(unsetterUpdate), builder).get();

		Content found = postService.findById(post.getValue("id").toString(), builder)
				.get().get();
		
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
	
	CollectionSchema findCollection(String name) {
		return schema.getCollections()
				.stream()
				.filter(c -> c.getName().equals(name))
				.findFirst()
				.orElse(null);
	}
	
}
