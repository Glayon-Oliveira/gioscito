package com.lmlasmo.gioscito;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.lmlasmo.gioscito.spring.container.MongoDBTestContainerConf;

import reactor.core.publisher.Mono;

@SpringBootTest
@AutoConfigureWebTestClient
@TestInstance(Lifecycle.PER_CLASS)
@Import(MongoDBTestContainerConf.class)
@ActiveProfiles("test")
class GioscitoApplicationTest {
	
	@Autowired
	private WebTestClient testClient;
	
	@Autowired(required = false)
	private ReactiveMongoTemplate template;
	
	@BeforeAll
	void setup() {
		testClient = testClient.mutate().responseTimeout(Duration.ofDays(1L)).build();
	}
	
	@BeforeAll
	@AfterEach
	protected void clean() {
		template.getMongoDatabase()
		.flatMap(d -> {
			return Mono.from(d.listCollectionNames())
					.flatMap(c -> Mono.from(d.getCollection(c).drop()));
		})
		.block();
	}
	
	@Test
	void shouldCreateUser() {
	    Map<?,?> user = createUser(
	            "john", 25, BigDecimal.valueOf(1234.56),
	            "admin", "Software Developer", true
	            );

	    assertThat(user.get("id")).isNotNull();
	    assertThat(user.get("username")).isEqualTo("john");
	    assertThat(user.get("age")).isEqualTo(25);
	    assertThat(user.get("balance")).isEqualTo(1234.56);
	    assertThat(user.get("role")).isEqualTo("admin");

	    Map<?,?> profile = (Map<?,?>) user.get("profile");

	    assertThat(profile.get("bio")).isEqualTo("Software Developer");
	    assertThat(profile.get("active")).isEqualTo(true);

	    assertThat(user.get("system")).isEqualTo("SYSTEM");
	}
	
	
	@SuppressWarnings("unchecked")
	@Test
	void shouldCreatePost() {
	    Map<?,?> author = createUser(
	            "john", 30, BigDecimal.valueOf(100),
	            "admin", "Author bio", true
	            );

	    Map<?,?> reviewer = createUser(
	            "mary", 25, BigDecimal.valueOf(200),
	            "user", "Reviewer bio", true
	            );

	    Map<?,?> collaborator = createUser(
	            "peter", 28, BigDecimal.valueOf(300),
	            "user", "Collaborator bio", true);

	    Map<?,?> post = createPost(
	            author.get("id"),
	            reviewer.get("id"),
	            List.of(collaborator.get("id"))
	            );

	    assertThat(post.get("id")).isNotNull();
	    assertThat(post.get("author")).isEqualTo(author.get("id"));
	    assertThat(post.get("reviewer")).isEqualTo(reviewer.get("id"));
	    assertThat(post.get("title")).isEqualTo("My first post");

	    assertThat(post.get("username")).isEqualTo("john");

	    Map<?,?> authorProfile = (Map<?,?>) post.get("author_profile");

	    assertThat(authorProfile.get("bio")).isEqualTo("Author bio");

	    Map<?,?> metadata = (Map<?,?>) post.get("metadata");

	    assertThat(metadata.get("source")).isEqualTo("runtime");
	    assertThat(metadata.get("notes")).isEqualTo("internal");

	    assertThat((List<Object>) post.get("collaborators"))
	            .containsExactly(collaborator.get("id"));

	    List<?> comments = (List<Object>) post.get("comments");

	    assertThat(comments).hasSize(1);

	    Map<?,?> comment = (Map<?,?>) comments.get(0);

	    assertThat(comment.get("message")).isEqualTo("First comment");
	    assertThat(comment.get("like")).isEqualTo(false);
	}
	
	
	@Test
	void shouldGetDocuments() {
	    Map<?,?> john = createUser(
	            "john", 30, BigDecimal.valueOf(100),
	            "admin", "Java Developer", true
	            );

	    Map<?,?> mary = createUser(
	            "mary", 25, BigDecimal.valueOf(200),
	            "user", "Backend Developer", true
	            );

	    Map<?,?> peter = createUser(
	            "peter", 20, BigDecimal.valueOf(300),
	            "user", "Frontend Developer", true
	            );

	    createPost(
	            john.get("id"),
	            mary.get("id"),
	            List.of(peter.get("id"))
	            );

	    Map<?,?> user = get("users", john.get("id").toString());

	    assertThat(user.get("username")).isEqualTo("john");
	    assertThat(((Map<?,?>) user.get("profile")).get("bio"))
	            .isEqualTo("Java Developer");

	    testClient.get()
	            .uri(uriBuilder -> uriBuilder
	                    .path("/users")
	                    .queryParam("username.eq", "mary")
	                    .build())
	            .exchange()
	            .expectStatus().isOk()
	            .expectBody()
	            .jsonPath("$[0].username").isEqualTo("mary");

	    testClient.get()
	            .uri(uriBuilder -> uriBuilder
	                    .path("/users")
	                    .queryParam("profile.bio.regex", "Frontend")
	                    .build())
	            .exchange()
	            .expectStatus().isOk()
	            .expectBody()
	            .jsonPath("$[0].username").isEqualTo("peter");

	    testClient.get()
	            .uri(uriBuilder -> uriBuilder
	                    .path("/posts")
	                    .queryParam("author", john.get("id"))
	                    .build())
	            .exchange()
	            .expectStatus().isOk()
	            .expectBody()
	            .jsonPath("$[0].title").isEqualTo("My first post");

	    testClient.get()
	            .uri(uriBuilder -> uriBuilder
	                    .path("/users")
	                    .queryParam("sort", "username")
	                    .queryParam("limit", "2")
	                    .build())
	            .exchange()
	            .expectStatus().isOk()
	            .expectBody()
	            .jsonPath("$.length()").isEqualTo(2)
	            .jsonPath("$[0].username").isEqualTo("john")
	            .jsonPath("$[1].username").isEqualTo("mary");
	}
	
	
	@SuppressWarnings("unchecked")
	@Test
	void shouldUpdatePostUsingSetter() {
	    Map<?,?> author = createUser(
	            "john", 30, BigDecimal.valueOf(100),
	            "admin", "Author bio", true
	            );

	    Map<?,?> reviewer = createUser(
	            "mary", 25, BigDecimal.valueOf(200),
	            "user", "Reviewer bio", true
	            );

	    Map<?,?> collaborator1 = createUser(
	            "peter", 20, BigDecimal.valueOf(300),
	            "user", "Collaborator 1", true
	            );

	    Map<?,?> collaborator2 = createUser(
	            "jane", 22, BigDecimal.valueOf(400),
	            "user", "Collaborator 2", true
	            );

	    Map<?,?> post = createPost(
	            author.get("id"),
	            reviewer.get("id"),
	            List.of(collaborator1.get("id"))
	            );

	    Map<String, Object> body = Map.of(
	            "$setter", Map.of(
	                    "title", "Updated Post",
	                    "metadata", Map.of(
	                            "notes", "updated"),
	                    "comments", Map.of(
	                            "$index", 0,
	                            "$value", Map.of(
	                            		"message", "New message",
	                                    "like", true)),
	                    "collaborators", Map.of(
	                            "$append", collaborator2.get("id"))));
	    
	    testClient.put()
	            .uri("/posts/{id}", post.get("id"))
	            .bodyValue(body)
	            .exchange()
	            .expectStatus().isOk();
	    
	    Map<?,?> updated = get("posts", post.get("id").toString());
	    
	    assertThat(updated.get("title"))
	            .isEqualTo("Updated Post");

	    Map<?,?> metadata = (Map<?,?>) updated.get("metadata");

	    assertThat(metadata.get("source"))
	            .isEqualTo("runtime");

	    assertThat(metadata.get("notes"))
	            .isEqualTo("updated");
	    
	    List<Object> collaborators = (List<Object>) updated.get("collaborators");

	    assertThat(collaborators)
	            .containsExactly(
	                    collaborator1.get("id"),
	                    collaborator2.get("id"));

	    List<?> comments = (List<Object>) updated.get("comments");
	    Map<?,?> comment = (Map<?,?>) comments.get(0);
	    
	    assertThat(comment.get("message"))
	            .isEqualTo("New message");

	    assertThat(comment.get("like"))
	            .isEqualTo(true);
	}
	
	
	@SuppressWarnings("unchecked")
	@Test
	void shouldUpdatePostUsingUnsetter() {
	    Map<?,?> author = createUser(
	            "john", 30, BigDecimal.valueOf(100),
	            "admin", "Author bio", true
	            );

	    Map<?,?> reviewer = createUser(
	            "mary", 25, BigDecimal.valueOf(200),
	            "user", "Reviewer bio", true
	            );

	    Map<?,?> collaborator = createUser(
	            "peter", 20, BigDecimal.valueOf(300),
	            "user", "Collaborator", true
	            );

	    Map<?,?> post = createPost(
	            author.get("id"),
	            reviewer.get("id"),
	            List.of(collaborator.get("id"))
	            );
	    
	    Map<String, Object> body = Map.of(
	            "$unsetter", Map.of(
	                    "metadata", Map.of(
	                            "notes", true),
	                    "comments", Map.of(
	                            "$index", 0,
	                            "$value", true)));

	    testClient.put()
	            .uri("/posts/{id}", post.get("id"))
	            .bodyValue(body)
	            .exchange()
	            .expectStatus().isOk();
	    
	    Map<?,?> updated = get("posts", post.get("id").toString());
	    
	    Map<?,?> metadata = (Map<?,?>) updated.get("metadata");

	    assertThat(metadata.get("source"))
	            .isEqualTo("runtime");
	    
	    assertThat(metadata.containsKey("notes"))
	            .isFalse();

	    List<Object> comments = (List<Object>) updated.get("comments");

	    assertThat(comments).isEmpty();

	    assertThat(updated.get("title"))
	            .isEqualTo("My first post");

	    assertThat(updated.get("author"))
	            .isEqualTo(author.get("id"));

	    assertThat(updated.get("reviewer"))
	            .isEqualTo(reviewer.get("id"));

	    assertThat((List<Object>) updated.get("collaborators"))
	            .containsExactly(collaborator.get("id"));
	}
	
	
	@Test
	void shouldDeleteDocuments() {
	    Map<?,?> user1 = createUser(
	            "john", 30, BigDecimal.valueOf(100),
	            "admin", "Author bio", true
	            );

	    Map<?,?> user2 = createUser(
	            "mary", 25, BigDecimal.valueOf(200),
	            "user", "Reviewer bio", true
	            );

	    delete("users", user1.get("id").toString());

	    testClient.get()
	            .uri("/users/" + user1.get("id"))
	            .exchange()
	            .expectStatus().isNotFound();

	    Map<?,?> remaining = get("users", user2.get("id").toString());

	    assertThat(remaining.get("username")).isEqualTo("mary");

	    testClient.delete()
	            .uri(uriBuilder -> uriBuilder
	                    .path("/users")
	                    .queryParam("username.eq", "mary")
	                    .build())
	            .exchange()
	            .expectStatus().isNoContent();

	    testClient.get()
	            .uri("/users/" + user2.get("id"))
	            .exchange()
	            .expectStatus().isNotFound();
	}
	
	
	private Map<?, ?> createUser(String username, int age, BigDecimal balance, String role, String bio, boolean active) {
	    Map<String, Object> body = Map.of(
	            "username", username,
	            "age", age,
	            "balance", balance,
	            "role", role,
	            "profile", Map.of(
	                    "bio", bio,
	                    "active", active));

	    return testClient.post()
	            .uri("/users")
	            .bodyValue(body)
	            .exchange()
	            .expectStatus().isCreated()
	            .expectBody(Map.class)
	            .returnResult()
	            .getResponseBody();
	}
	
	
	private Map<?, ?> createPost(Object author, Object reviewer, List<?> collaborators) {
	    Map<String, Object> body = Map.of(
	            "author", author,
	            "reviewer", reviewer,
	            "collaborators", collaborators,
	            "title", "My first post",
	            "comments", List.of(
	                    Map.of(
	                            "message", "First comment",
	                            "like", false)),
	            "metadata", Map.of(
	                    "notes", "internal"));

	    return testClient.post()
	            .uri("/posts")
	            .bodyValue(body)
	            .exchange()
	            .expectStatus().isCreated()
	            .expectBody(Map.class)
	            .returnResult()
	            .getResponseBody();
	}
	
	private Map<?,?> get(String collection, String id) {
	    return testClient.get()
	            .uri("/" + collection + "/" + id)
	            .exchange()
	            .expectStatus().isOk()
	            .expectBody(Map.class)
	            .returnResult()
	            .getResponseBody();
	}
	
	private void delete(String collection, String id) {
	    testClient.delete()
	            .uri("/" + collection + "/" + id)
	            .exchange()
	            .expectStatus().isNoContent();
	}

}
