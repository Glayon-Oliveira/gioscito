package com.lmlasmo.gioscito.property;

import static com.lmlasmo.gioscito.tool.FlowExecutionTestTool.create;
import static com.lmlasmo.gioscito.tool.FlowExecutionTestTool.delete;
import static com.lmlasmo.gioscito.tool.FlowExecutionTestTool.find;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.lmlasmo.gioscito.AbstractFlowTest;
import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.schema.property.support.DeleteRestrictedException;

@TestInstance(Lifecycle.PER_CLASS)
public class CascadeDeletePropertyTest extends AbstractFlowTest {

	@Test
	void shouldCascadeDeletePostsBySimpleRelationship() throws Throwable {
		FullSchema schema = schemaTestTool.loadSchema("/schema/property/test-cascade-delete.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(schema, contentTestTool);
	    
		Content user = create("users", Map.of("username", UUID.randomUUID().toString()), executor);

		String userId = user.getValue("id").toString();

		create("posts", Map.of("author", userId), executor);

		delete("users", userId, executor);

		List<Content> posts = find("posts", Map.of("author.eq", userId), executor);

		assertTrue(posts.isEmpty());
	}

	@Test
	void shouldCascadeDeletePostsByArrayRelationship() throws Throwable {
		FullSchema schema = schemaTestTool.loadSchema("/schema/property/test-cascade-delete.yaml");
	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(schema, contentTestTool);
	    
		Content u1 = create("users", Map.of("username", UUID.randomUUID().toString()), executor);

		Content u2 = create("users", Map.of("username", UUID.randomUUID().toString()), executor);

		String id1 = u1.getValue("id").toString();

		create("posts", Map.of("collaborators", List.of(id1, u2.getValue("id"))), executor);

		delete("users", id1, executor);

		List<Content> posts = find("posts", Map.of("collaborators.eq", id1), executor);

		assertTrue(posts.isEmpty());
	}

	@RepeatedTest(2)
	void shouldRestrictDeletingReferencedUserBySimpleRelationship(RepetitionInfo info) throws Throwable {
		FullSchema schema = schemaTestTool.loadSchema("/schema/property/test-restrict-cascade-delete.yaml");
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(schema, contentTestTool);
		
		String fieldName = info.getCurrentRepetition() == 2 ? "author" : "featured_author";

		Content user = create("users", Map.of("username", UUID.randomUUID().toString()), executor);

		String userId = user.getValue("id").toString();

		create("posts", Map.of(fieldName, userId), executor);

		assertThrows(DeleteRestrictedException.class, () -> delete("users", userId, executor));
	}

	@Test
	void shouldRestrictDeletingReferencedUserByArrayRelationship() throws Throwable {
		FullSchema schema = schemaTestTool.loadSchema("/schema/property/test-restrict-cascade-delete.yaml");
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(schema, contentTestTool);
		
		Content u1 = create("users", Map.of("username", UUID.randomUUID().toString()), executor);

		Content u2 = create("users", Map.of("username", UUID.randomUUID().toString()), executor);

		String id1 = u1.getValue("id").toString();

		create("posts", Map.of("collaborators", List.of(id1, u2.getValue("id"))), executor);

		assertThrows(DeleteRestrictedException.class, () -> delete("users", id1, executor));
	}
	
}
