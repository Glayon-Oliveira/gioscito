package com.lmlasmo.gioscito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCollection;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
import com.lmlasmo.gioscito.core.flow.data.PsCriteria;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.flow.data.InMemoryCRUDRepository;

class RepositoryTest {
	
	private InMemoryCRUDRepository repository;
	
	@BeforeEach
	void setup() {
		repository = new InMemoryCRUDRepository();
	}

	@Test
	void shouldSave() {
		Map<String, Object> body = body();
		
		Content result = repository.save("user", new Content(body)).get().get();
		
		body.put("id", result.getValue("id"));
		
		assertEquals(new HashMap<>(body), new HashMap<>(result.toMap()));
	}
	

	
	@SuppressWarnings("unchecked")
	@Test
	void shouldUpdateByIdWithSetter() {
		Map<String, Object> body = body();
		
		Content result = repository.save("user", new Content(body)).get().get();
		
		String id = result.getValue("id").toString();
		
		SetterUpdateContent setter = setter();
		
		result = repository.updateById("user", id, new UpdateContent(setter)).get().get();
		
		assertEquals(6, getFromContent(result, "level"));
		assertEquals("New bio", getFromContent(result, "profile.bio"));
		
		assertThatCollection(getFromContent(result, Collection.class, "profile.hobbies"))
		.containsExactly("Gaming", "Reading", "Football");
		
		assertThatCollection(getFromContent(result, Collection.class, "orders"))
		.element(1)
		.isEqualTo("PAID");
		
		assertThatCollection(getFromContent(result, Collection.class, "tags"))
		.containsExactly("gama");
	}
	
	@SuppressWarnings("unchecked")
	@Test
	void shouldUpdateByIdWithUnsetter() {
		Map<String, Object> body = body();
		
		Content result = repository.save("user", new Content(body)).get().get();
		
		String id = result.getValue("id").toString();
		
		UnsetterUpdateContent unsetter = unsetter();
		
		result = repository.updateById("user", id, new UpdateContent(unsetter)).get().get();
		
		assertThat(getFromContent(result, Map.class, "profile"))
		.doesNotContainKey("bio");
		
		assertThat(result.toMap())
		.doesNotContainKey("tags");
		
		assertThatCollection(getFromContent(result, Collection.class, "orders"))
		.hasSize(1)
		.element(0)
		.satisfies(i -> {
			assertThat(assertInstanceOf(Map.class, i))
			.extractingByKey("id")
			.isEqualTo(2);
		});
	}
	
	@Test
	void shouldUpdateByQuery() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		body.put("level", 8);
		repository.save("user", new Content(body)).get();

		body = body();
		body.put("enabled", false);
		body.put("level", 10);
		repository.save("user", new Content(body)).get();

		SetterUpdateContent setter = new SetterUpdateContent();
		setter.put("profile.bio", new ValueSetterElement<>("Updated"));

		long updated = repository.update(
				"user",
				PsQuery.of(
						PsCriteria.where("level")
								.gte(8)
								.and(PsCriteria.where("enabled").eq(true))),
				new UpdateContent(setter))
				.get()
				.get();

		assertEquals(1, updated);

		List<Content> result = repository.find("user", PsQuery.empty())
				.toSingler()
				.get()
				.get();

		assertThat(result)
				.filteredOn(i -> Objects.equals(i.getValue("level"), 8))
				.singleElement()
				.satisfies(i -> assertEquals("Updated", getFromContent(i, "profile.bio")));

		assertThat(result)
				.filteredOn(i -> Objects.equals(i.getValue("level"), 10))
				.singleElement()
				.satisfies(i -> assertNull(getFromContent(i, "profile.bio")));

		assertThat(result)
				.filteredOn(i -> Objects.equals(i.getValue("level"), 5))
				.singleElement()
				.satisfies(i -> assertNull(getFromContent(i, "profile.bio")));
	}

	@Test
	void shouldDeleteById() {
		Content result = repository.save("user", content()).get().get();
		
		String id = result.getValue("id").toString();
		
		long total = repository.deleteById("user", id).get().get();
		
		assertEquals(1, total);
		
		assertThat(repository.findById("user", id).get())
		.isEmpty();
	}
	
	@Test
	void shouldDeleteByQuery() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		body.put("level", 8);
		repository.save("user", new Content(body)).get();

		body = body();
		body.put("enabled", false);
		body.put("level", 10);
		repository.save("user", new Content(body)).get();

		long deleted = repository.delete(
				"user",
				PsQuery.of(
						PsCriteria.where("level")
								.gte(8)
								.and(PsCriteria.where("enabled").eq(true))))
				.get()
				.get();

		assertEquals(1, deleted);

		List<Content> result = repository.find("user", PsQuery.empty())
				.toSingler()
				.get()
				.get();

		assertThat(result)
				.hasSize(2);

		assertThat(result)
				.extracting(i -> i.getValue("level"))
				.containsExactlyInAnyOrder(5, 10);
	}
	
	
	
	@Test
	void shouldExistsByQuery() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		body.put("enabled", false);
		repository.save("user", new Content(body)).get();

		boolean exists = repository.exists(
				"user",
				PsQuery.of(
						PsCriteria.where("enabled")
								.eq(true)
								.and(PsCriteria.where("profile.age").gte(18))))
				.get()
				.get();

		assertTrue(exists);

		exists = repository.exists(
				"user",
				PsQuery.of(
						PsCriteria.where("enabled")
								.eq(false)
								.and(PsCriteria.where("profile.age").lt(18))))
				.get()
				.get();

		assertFalse(exists);
	}
	
	
	
	@Test
	void shouldFindById() {
		Map<String, Object> body = body();
		
		Content result = repository.save("user", new Content(body)).get().get();
		
		String id = result.getValue("id").toString();
		
		result = repository.findById("user", id).get().get();
		
		body.put("id", result.getValue("id"));
		assertEquals(new HashMap<>(body), new HashMap<>(result.toMap()));
	}
	
	@Test
	void shouldFindByEq() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		body.put("username", "Mary");
		repository.save("user", new Content(body)).get();

		List<Content> result = repository.find("user", PsQuery.of(PsCriteria.where("username").eq("User23")))
				.toSingler()
				.get().get();

		assertThat(result)
			.hasSize(1)
			.first()
			.extracting(i -> i.getValue("username"))
			.isEqualTo("User23");
	}

	@Test
	void shouldFindByGt() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		body.put("level", 3);
		repository.save("user", new Content(body)).get();

		body = body();
		body.put("level", 8);
		repository.save("user", new Content(body)).get();

		List<Content> result = repository.find("user", PsQuery.of(PsCriteria.where("level").gt(5)))
				.toSingler()
				.get().get();

		assertThat(result)
			.hasSize(1)
			.first()
			.extracting(i -> i.getValue("level"))
			.isEqualTo(8);
	}

	@Test
	void shouldFindByGte() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		body.put("level", 3);
		repository.save("user", new Content(body)).get();

		body = body();
		body.put("level", 8);
		repository.save("user", new Content(body)).get();

		List<Content> result = repository.find("user", PsQuery.of(PsCriteria.where("level").gte(5)))
				.toSingler()
				.get().get();

		assertThat(result)
			.extracting(i -> i.getValue("level"))
			.containsExactlyInAnyOrder(5, 8);
	}

	@Test
	void shouldFindByLt() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		body.put("level", 3);
		repository.save("user", new Content(body)).get();

		body = body();
		body.put("level", 8);
		repository.save("user", new Content(body)).get();

		List<Content> result = repository.find("user", PsQuery.of(PsCriteria.where("level").lt(5)))
				.toSingler()
				.get().get();

		assertThat(result)
			.extracting(i -> i.getValue("level"))
			.containsExactly(3);
	}
	
	@Test
	void shouldFindByLte() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		body.put("level", 3);
		repository.save("user", new Content(body)).get();

		body = body();
		body.put("level", 8);
		repository.save("user", new Content(body)).get();

		List<Content> result = repository.find(
				"user",
				PsQuery.of(PsCriteria.where("level").lte(5)))
				.toSingler()
				.get()
				.get();

		assertThat(result)
				.extracting(i -> i.getValue("level"))
				.containsExactlyInAnyOrder(5, 3);
	}

	@SuppressWarnings("unchecked")
	@Test
	void shouldFindByIn() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		body.put("roles", List.of("USER"));
		repository.save("user", new Content(body)).get();

		body = body();
		body.put("roles", List.of("GUEST"));
		repository.save("user", new Content(body)).get();

		List<Content> result = repository.find(
				"user",
				PsQuery.of(PsCriteria.where("roles").in(List.of("ADMIN"))))
				.toSingler()
				.get()
				.get();

		assertThat(result)
				.hasSize(1);

		assertThat(getFromContent(result.get(0), Collection.class, "roles"))
				.containsExactly("USER", "ADMIN");
	}

	@Test
	void shouldFindByNin() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		body.put("roles", List.of("USER"));
		repository.save("user", new Content(body)).get();

		body = body();
		body.put("roles", List.of("GUEST"));
		repository.save("user", new Content(body)).get();

		List<Content> result = repository.find(
				"user",
				PsQuery.of(PsCriteria.where("roles").nin(List.of("ADMIN"))))
				.toSingler()
				.get()
				.get();

		assertThat(result)
				.hasSize(2);

		assertThat(result)
				.extracting(i -> getFromContent(i, Collection.class, "roles"))
				.containsExactlyInAnyOrder(
						List.of("USER"),
						List.of("GUEST")
						);
	}

	@SuppressWarnings("unchecked")
	@Test
	void shouldFindByExists() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		Map<String, Object> profile = (Map<String, Object>) body.get("profile");
		profile.remove("bio");
		repository.save("user", new Content(body)).get();

		List<Content> result = repository.find(
				"user",
				PsQuery.of(PsCriteria.where("profile.bio").exists(true)))
				.toSingler()
				.get()
				.get();

		assertThat(result)
				.hasSize(1);

		assertThat(getFromContent(result.get(0), Map.class, "profile"))
				.containsKey("bio");
	}
	
	@Test
	void shouldFindByRegex() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		body.put("email", "other@example.com");
		repository.save("user", new Content(body)).get();

		List<Content> result = repository.find(
				"user",
				PsQuery.of(PsCriteria.where("email").regex(".*test\\.com")))
				.toSingler()
				.get()
				.get();

		assertThat(result)
				.hasSize(1)
				.first()
				.extracting(i -> i.getValue("email"))
				.isEqualTo("example@test.com");
	}

	@Test
	void shouldFindByNot() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		body.put("level", 8);
		repository.save("user", new Content(body)).get();

		List<Content> result = repository.find(
				"user",
				PsQuery.of(PsCriteria.where("level").gt(5).not()))
				.toSingler()
				.get()
				.get();

		assertThat(result)
				.hasSize(1)
				.first()
				.extracting(i -> i.getValue("level"))
				.isEqualTo(5);
	}

	@Test
	void shouldFindByAnd() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		body.put("enabled", false);
		repository.save("user", new Content(body)).get();

		body = body();
		body.put("level", 2);
		repository.save("user", new Content(body)).get();

		List<Content> result = repository.find(
				"user",
				PsQuery.of(
						PsCriteria.where("level")
								.gte(5)
								.and(PsCriteria.where("enabled").eq(true))))
				.toSingler()
				.get()
				.get();

		assertThat(result)
				.hasSize(1)
				.first()
				.extracting(i -> i.getValue("enabled"))
				.isEqualTo(true);
	}

	@Test
	void shouldFindByOr() {
		repository.save("user", content()).get();

		Map<String, Object> body = body();
		body.put("username", "Mary");
		body.put("level", 2);
		repository.save("user", new Content(body)).get();

		body = body();
		body.put("username", "Peter");
		body.put("level", 8);
		repository.save("user", new Content(body)).get();

		List<Content> result = repository.find(
				"user",
				PsQuery.of(
						PsCriteria.where("username")
								.eq("Mary")
								.or(PsCriteria.where("level").gt(5))))
				.toSingler()
				.get()
				.get();

		assertThat(result)
				.hasSize(2);

		assertThat(result)
				.extracting(i -> i.getValue("username"))
				.containsExactlyInAnyOrder("Mary", "Peter");
	}
	
	
	
	private SetterUpdateContent setter() {
		SetterUpdateContent setter = new SetterUpdateContent();
		setter.put("level", new ValueSetterElement<>(6));
		setter.put("profile.bio", new ValueSetterElement<>("New bio"));
		setter.put("profile.hobbies", new AppendSetterElement(new ValueSetterElement<>("Football")));
		setter.put("orders", new IndexSetterElement(1, new ValueSetterElement<>("PAID")));
		setter.put("tags", new ArraySetterElement(List.of(new ValueSetterElement<>("gama"))));
		
		return setter;
	}
	
	private UnsetterUpdateContent unsetter() {
		UnsetterUpdateContent unsetter = new UnsetterUpdateContent();
		unsetter.put("profile.bio", new ValueUnsetterElement(true));
		unsetter.put("orders", new IndexUnsetterElement(0, new ValueUnsetterElement(true)));
		unsetter.put("tags", new ValueUnsetterElement(true));
		
		return unsetter;
	}
	
	
	private Object getFromContent(Content content, String path) {
		return getFromContent(content.toMap(), path);
	}
	
	private <T> T getFromContent(Content content, Class<T> clazz, String path) {
		return getFromContent(content.toMap(), clazz, path);
	}
	
	@SuppressWarnings("unchecked")
	private <T> T getFromContent(Map<String, Object> content, Class<T> clazz, String path) {
		return (T) getFromContent(content, path);
	}
	
	private Object getFromContent(Map<String, Object> content, String path) {
		String[] parts = path.split("\\.");
		
		Object current = content.get(parts[0]);
		
		for(int cc = 1; cc < parts.length; cc++) {
			Map<?,?> map = (Map<?,?>) current;
			
			current = map.get(parts[cc]);
		}
		
		return current;
	}
	
	Content content() {
		return new Content(body());
	}
	
	Map<String, Object> body() {
	    Map<String, Object> address = new HashMap<>();
	    address.put("street", "Main Street");
	    address.put("number", 123);
	    address.put("city", "New York");
	    address.put("zipCode", "10001");
	    address.put("complement", null);

	    Map<String, Object> profile = new HashMap<>();
	    profile.put("name", "John");
	    profile.put("age", 20);
	    profile.put("bio", null);
	    profile.put("verified", true);
	    profile.put("score", 9.8);
	    profile.put("address", address);
	    profile.put("hobbies", List.of("Gaming", "Reading"));

	    Map<String, Object> order1 = new HashMap<>();
	    order1.put("id", 1);
	    order1.put("status", "PAID");
	    order1.put("total", 250.75);

	    Map<String, Object> order2 = new HashMap<>();
	    order2.put("id", 2);
	    order2.put("status", "PENDING");
	    order2.put("total", 89.90);

	    Map<String, Object> body = new HashMap<>();
	    body.put("id", 100L);
	    body.put("username", "User23");
	    body.put("email", "example@test.com");
	    body.put("enabled", true);
	    body.put("level", 5);
	    body.put("roles", List.of("USER", "ADMIN"));
	    body.put("tags", List.of("beta", "premium"));
	    body.put("profile", profile);
	    body.put("orders", List.of(order1, order2));
	    body.put("metadata", Map.of(
	            "createdBy", "system",
	            "version", 1
	    ));

	    return body;
	}
	
}
