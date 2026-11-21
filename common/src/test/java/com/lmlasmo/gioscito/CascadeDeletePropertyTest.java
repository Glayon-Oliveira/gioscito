package com.lmlasmo.gioscito;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import com.lmlasmo.gioscito.schema.property.support.DeleteRestrictedException;
import com.lmlasmo.gioscito.tool.ContextTestTool;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

@TestInstance(Lifecycle.PER_CLASS)
public class CascadeDeletePropertyTest {
	
	FullSchema schema;
	FullSchema schemaWithRestriction;
	
	@BeforeAll
	void setup() throws Throwable {
		schema = SchemaTestTool.loadSchema("/schema/property/test-cascade-delete.yaml");
		schemaWithRestriction = SchemaTestTool.loadSchema("/schema/property/test-restrict-cascade-delete.yaml");
	}
	
	@AfterEach
	void down() {
		ContextTestTool.clearRepository();
	}

	@Test
	void shouldCascadeDeletePostsBySimpleRelationship() {
		SinglerContextBuilder builder = new SimpleReactiveBuilder();
		
		CollectionSchema userCollection = findCollection("users");
		CollectionSchema postCollection = findCollection("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
		
		Content user = new Content(Map.of("username", UUID.randomUUID().toString()));
		
		user = userService.save(user, builder).get().get();
		String userId = user.getValue("id").toString();
		
		Content post = new Content(Map.of("author", userId));
		
		post = postService.save(post, builder).get().get();
		
		userService.deleteById(userId, builder).get();
		
		List<Content> posts = postService.find(PsQuery.of(PsCriteria.where("author").eq(userId)), builder)
			.toSingler()
			.get().get();
		
		assertTrue(posts.isEmpty());
	}

	@Test
	void shouldCascadeDeletePostsByArrayRelationship() {
		SinglerContextBuilder builder = new SimpleReactiveBuilder();
		
		CollectionSchema userCollection = findCollection("users");
		CollectionSchema postCollection = findCollection("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
	    
		Content u1 = new Content(Map.of("username", UUID.randomUUID().toString()));
		Content u2 = new Content(Map.of("username", UUID.randomUUID().toString()));
		
		u1 = userService.save(u1, builder).get().get();
		u2 = userService.save(u2, builder).get().get();
		
		String id1 = u1.getValue("id").toString();
		String id2 = u2.getValue("id").toString();
		
		Content post = new Content(Map.of("collaborators", List.of(id1, id2)));
		post = postService.save(post, builder).get().get();

		userService.deleteById(id1, builder).get();

		List<Content> posts = postService.find(PsQuery.of(PsCriteria.where("collaborators").eq(id1)), builder)
				.toSingler()
				.get()
				.get();

		assertTrue(posts.isEmpty());
	}

	@Test
	void shouldRestrictDeletingReferencedUserBySimpleRelationship() {
		SinglerContextBuilder builder = new SimpleReactiveBuilder();
		
		CollectionSchema userCollection = findCollectionFromRestricted("users");
		CollectionSchema postCollection = findCollectionFromRestricted("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
		
		Content user = new Content(Map.of("username", UUID.randomUUID().toString()));
		user = userService.save(user, builder).get().get();

		String userId = user.getValue("id").toString();
		
		postService.save(new Content(Map.of("featured_author", userId)), builder).get();

		assertThrows(DeleteRestrictedException.class, () -> {
			try {
				userService.deleteById(userId, builder).get();	
			}catch(Exception e) {
				throw (e.getCause() != null) ? e.getCause() : e;
			}
		});
	}

	@Test
	void shouldRestrictDeletingReferencedUserByArrayRelationship() {
		SinglerContextBuilder builder = new SimpleReactiveBuilder();
		
		CollectionSchema userCollection = findCollectionFromRestricted("users");
		CollectionSchema postCollection = findCollectionFromRestricted("posts");
		
		CRUDService userService = CRUDService.newInstance(ContextTestTool.CONTEXT, userCollection);
		CRUDService postService = CRUDService.newInstance(ContextTestTool.CONTEXT, postCollection);
		
		Content u1 = userService.save(
				new Content(Map.of("username", UUID.randomUUID().toString())),
				builder)
				.get().get();
		
		Content u2 = userService.save(
				new Content(Map.of("username", UUID.randomUUID().toString())),
					builder)
				.get().get(); 
				
		String id1 = u1.getValue("id").toString();
		
		postService.save(
				new Content(Map.of("collaborators", List.of(id1, u2.getValue("id")))),
				builder)
				.get();

		assertThrows(DeleteRestrictedException.class, () -> {
			try {
				userService.deleteById(id1, builder).get();	
			}catch(Exception e) {
				throw (e.getCause() != null) ? e.getCause() : e;
			}
		});
	}
	
	public CollectionSchema findCollection(String name) {
		return schema.getCollections()
				.stream()
				.filter(c -> c.getName().equals(name))
				.findFirst()
				.orElse(null);
	}
	
	public CollectionSchema findCollectionFromRestricted(String name) {
		return schemaWithRestriction.getCollections()
				.stream()
				.filter(c -> c.getName().equals(name))
				.findFirst()
				.orElse(null);
	}
	
}
