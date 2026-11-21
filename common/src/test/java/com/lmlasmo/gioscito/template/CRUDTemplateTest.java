package com.lmlasmo.gioscito.template;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.lmlasmo.gioscito.core.flow.FlowException;
import com.lmlasmo.gioscito.core.flow.InputMetadata;
import com.lmlasmo.gioscito.core.flow.PipeExecutor;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.flow.content.UnknownFieldsException;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.flow.ExecutionMetadata;
import com.lmlasmo.gioscito.flow.SimpleReactiveSingler;
import com.lmlasmo.gioscito.tool.ContextTestTool;
import com.lmlasmo.gioscito.tool.PipeTestTool;
import com.lmlasmo.gioscito.tool.SchemaTestTool;
import com.lmlasmo.gioscito.util.ParametizedType;

@TestInstance(Lifecycle.PER_CLASS)
class CRUDTemplateTest {

    private final String COLLECTION = "tasks";
    private FullSchema schema;
    private PipeExecutor createExecutor;
    private PipeExecutor updateExecutor;
    private PipeExecutor updateByIdExecutor;
    private PipeExecutor findExecutor;
    private PipeExecutor findByIdExecutor;
    private PipeExecutor deleteExecutor;
    private PipeExecutor deleteByIdExecutor;
    
    @AfterEach
    void down() {
    	schema = null;
    	
    	createExecutor = null;
        updateExecutor = null;
        updateByIdExecutor = null;
        findExecutor = null;
        findByIdExecutor = null;
        deleteExecutor = null;
        deleteByIdExecutor = null;
    	
    	ContextTestTool.clearRepository();
    }

    @ParameterizedTest
    @CsvSource({
    	"/schema/pipe/crud-test-pipe.yaml",
    	"/schema/resources/crud-resource-test.yaml"
    })
    void shouldCreate(String source) throws IOException {
    	load(source);
    	
    	ExecutionMetadata metadata = create("Task #1");
    	
        Content created = metadata.getValue(new ParametizedType<>());

        assertNotNull(created.getValue("id"));
        assertEquals("Task #1", created.getValue("name"));
        assertEquals("Description", created.getValue("description"));
        assertEquals(List.of(), created.getValue("subtasks"));
        assertEquals("ACTIVE", created.getValue("status"));
        assertNotNull(created.getValue("created_at"));
        assertNotNull(created.getValue("updated_at"));

        assertNotNull(findById(created.getValue("id").toString()));
    }

    @ParameterizedTest
    @CsvSource({
    	"/schema/pipe/crud-test-pipe.yaml",
    	"/schema/resources/crud-resource-test.yaml"
    })
    void shouldCreateWithoutRequiredName(String source) throws IOException {
    	load(source);
    	
        Content content = new Content(Map.of(
        		"description", "Description",
                "subtasks", List.of()
        		));

        assertThrows(Exception.class, () -> ((ReactiveSingler<?>) createExecutor.exec(
        		singler(List.of(COLLECTION), "POST", Map.of(), content)
                )).get());
    }

    @ParameterizedTest
    @CsvSource({
    	"/schema/pipe/crud-test-pipe.yaml",
    	"/schema/resources/crud-resource-test.yaml"
    })
    void shouldCreateWithBlankName(String source) throws IOException {
    	load(source);
    	
        Content content = new Content(Map.of(
        		"name", " ",
                "description", "Description",
                "subtasks", List.of()
                ));

        assertThrows(Exception.class, () -> ((ReactiveSingler<?>) createExecutor.exec(
        		singler(List.of(COLLECTION), "POST", Map.of(), content)
        		)).get());
    }

    @ParameterizedTest
    @CsvSource({
    	"/schema/pipe/crud-test-pipe.yaml",
    	"/schema/resources/crud-resource-test.yaml"
    })
    void shouldCreateWithInvalidStatus(String source) throws IOException {
    	load(source);
    	
        Content content = new Content(Map.of(
                "name", "Task",
                "description", "Description",
                "subtasks", List.of(),
                "status", "INVALID"
                ));

        assertThrows(Exception.class, () ->  ((ReactiveSingler<?>) createExecutor.exec(
        		singler(List.of(COLLECTION), "POST", Map.of(), content)
                )).get());
    }

    @ParameterizedTest
    @CsvSource({
    	"/schema/pipe/crud-test-pipe.yaml",
    	"/schema/resources/crud-resource-test.yaml"
    })
    void shouldUpdate(String source) throws IOException {
    	load(source);
    	
    	ExecutionMetadata metadata = create("Task #1");
    	
        Content created = metadata.getValue(new ParametizedType<>());
        String id = created.getValue("id").toString();

        ((ReactiveSingler<?>) updateExecutor.exec(singler(
        		List.of(COLLECTION),
        		"PUT",
        		Map.of("id.eq", id),
        		updateContent(Map.of(
        				"name", "Task #2",
        				"description", "Updated"
        				))
                ))).get();

        metadata = findById(id);
        
        Content updated = metadata.getValue(new ParametizedType<>());

        assertEquals("Task #2", updated.getValue("name"));
        assertEquals("Updated", updated.getValue("description"));
        assertEquals("ACTIVE", updated.getValue("status"));
        assertEquals(created.getValue("created_at"), updated.getValue("created_at"));
    }

    @ParameterizedTest
    @CsvSource({
    	"/schema/pipe/crud-test-pipe.yaml",
    	"/schema/resources/crud-resource-test.yaml"
    })
    void shouldUpdateById(String source) throws IOException {
    	load(source);

    	ExecutionMetadata metadata = create("Task #1");
    	
        Content created = metadata.getValue(new ParametizedType<>());
        String id = created.getValue("id").toString();

        updateById(id, updateContent(Map.of(
                "name", "Task #2",
                "description", "Updated"
        )));

        metadata = findById(id);
        
        Content updated = metadata.getValue(new ParametizedType<>());

        assertEquals("Task #2", updated.getValue("name"));
        assertEquals("Updated", updated.getValue("description"));
        assertEquals("ACTIVE", updated.getValue("status"));
        assertEquals(
                created.getValue("created_at"),
                updated.getValue("created_at")
        );
    }
    
    @Test
    void shouldThrowExceptionWhenUpdateById() throws IOException {
    	load("/schema/resources/crud-resource-test.yaml");
    	
        assertThrows(FlowException.class, () -> updateById(UUID.randomUUID().toString(), new UpdateContent()));
    }

    @ParameterizedTest
    @CsvSource({
    	"/schema/pipe/crud-test-pipe.yaml",
    	"/schema/resources/crud-resource-test.yaml"
    })
    void shouldFind(String source) throws IOException {
    	load(source);
    	
        create("Task #1");
        create("Task #2");

        ExecutionMetadata metadata = find(Map.of("name.eq", "Task #1"));
    	
        List<Content> result = metadata.getValue(new ParametizedType<>());

        assertEquals(1, result.size());
        assertEquals("Task #1", result.get(0).getValue("name"));
    }

    @ParameterizedTest
    @CsvSource({
    	"/schema/pipe/crud-test-pipe.yaml",
    	"/schema/resources/crud-resource-test.yaml"
    })
    void shouldFindById(String source) throws IOException {
    	load(source);

    	ExecutionMetadata metadata = create("Task #1");
    	
        Content created = metadata.getValue(new ParametizedType<>());

        metadata = findById(created.getValue("id").toString());
    	
        Content result = metadata.getValue(new ParametizedType<>());

        assertEquals(created.getValue("id"), result.getValue("id"));
        assertEquals("Task #1", result.getValue("name"));
    }
    
    @Test
    void shouldThrowExceptionWhenFindById() throws IOException {
    	load("/schema/resources/crud-resource-test.yaml");
    	
        assertThrows(FlowException.class, () -> findById(UUID.randomUUID().toString()));
    }

    @ParameterizedTest
    @CsvSource({
    	"/schema/pipe/crud-test-pipe.yaml",
    	"/schema/resources/crud-resource-test.yaml"
    })
    void shouldDelete(String source) throws IOException {
    	load(source);
    	
    	ExecutionMetadata metadata = create("Task #1");
    	
        Content created = metadata.getValue(new ParametizedType<>());
        String id = created.getValue("id").toString();
        
        delete(Map.of("id.eq", id));

        if(source.contains("crud-resource-test")) {
        	assertThrows(FlowException.class, () -> findById(id));
        }else {
        	assertNull(findById(id).getValue());
        }
    }

    @ParameterizedTest
    @CsvSource({
    	"/schema/pipe/crud-test-pipe.yaml",
    	"/schema/resources/crud-resource-test.yaml"
    })
    void shouldDeleteById(String source) throws IOException {
    	load(source);
    	
    	ExecutionMetadata metadata = create("Task #1");
    	
        Content created = metadata.getValue(new ParametizedType<>());
        String id = created.getValue("id").toString();

        deleteById(id);

        if(source.contains("crud-resource-test")) {
        	assertThrows(FlowException.class, () -> findById(id));
        }else {
        	assertNull(findById(id).getValue());
        }
    }
    
    @Test
    void shouldThrowExceptionWhenDeleteById() throws IOException {
    	load("/schema/resources/crud-resource-test.yaml");
    	
        assertThrows(FlowException.class, () -> deleteById(UUID.randomUUID().toString()));
    }

    @Test
    void shouldUpdateQueryCannotUseIgnoredFields() throws IOException {
    	load("/schema/pipe/crud-test-pipe.yaml");
    	
    	ExecutionMetadata metadata = create("Task #1");
    	
        Content created = metadata.getValue(new ParametizedType<>());
        String id = created.getValue("id").toString();

        assertThrows(Exception.class, () -> ((ReactiveSingler<?>) updateExecutor.exec(
        		singler(
        			List.of(COLLECTION),
        			"PUT",
        			Map.of("created_at.eq", created.getValue("created_at").toString()),
        			updateContent(Map.of("name", "Task #2"))
        			)
        		)).get());

        assertThrows(Exception.class, () -> ((ReactiveSingler<?>) updateExecutor.exec(
        		singler(
        			List.of(COLLECTION),
        			"PUT",
        			Map.of("updated_at.eq", created.getValue("updated_at").toString()),
        			updateContent(Map.of("name", "Task #2"))
        			)
                )).get());

        assertThrows(Exception.class, () -> ((ReactiveSingler<?>) updateExecutor.exec(
        		singler(
        			List.of(COLLECTION),
        			"PUT",
        			Map.of("status.eq", "ACTIVE"),
        			updateContent(Map.of("name", "Task #2"))
        			)
                )).get());
        
        metadata = findById(id);
    	
        Content result = metadata.getValue(new ParametizedType<>());

        assertEquals("Task #1", result.getValue("name"));
    }

    @Test
    void shouldFindQueryCannotUseIgnoredFields() throws IOException {
    	load("/schema/pipe/crud-test-pipe.yaml");
    	
        assertThrows(Exception.class, () -> find(Map.of("created_at.eq", "2026-01-01T00:00:00Z")));
        assertThrows(Exception.class, () -> find(Map.of("updated_at.eq", "2026-01-01T00:00:00Z")));
        assertThrows(Exception.class, () -> find(Map.of("status.eq", "ACTIVE")));
    }

    @Test
    void shouldDeleteQueryCannotUseIgnoredFields() throws IOException {
    	load("/schema/pipe/crud-test-pipe.yaml");
    	
        assertInstanceOf(UnknownFieldsException.class,
        		assertThrows(RuntimeException.class, () ->  delete(Map.of("created_at.eq", "2026-01-01T00:00:00Z")))
        		.getCause()
        		);
        
        assertInstanceOf(UnknownFieldsException.class,
        		assertThrows(RuntimeException.class, () ->  delete(Map.of("updated_at.eq", "2026-01-01T00:00:00Z")))
        		.getCause()
        		);
        
        assertInstanceOf(UnknownFieldsException.class,
        		assertThrows(RuntimeException.class, () -> delete(Map.of("status.eq", "ACTIVE")))
        		.getCause()
        		);
    }

    @Test
    void shouldUpdateBodyCannotChangeIgnoredFields() throws IOException {
    	load("/schema/pipe/crud-test-pipe.yaml");
    	
    	ExecutionMetadata metadata = create("Task #1");
    	
        Content created = metadata.getValue(new ParametizedType<>());
        String id = created.getValue("id").toString();

        updateById(id, updateContent(Map.of(
                "name", "Task #2",
                "status", "DEACTIVE",
                "created_at", "2000-01-01T00:00:00Z",
                "updated_at", "2000-01-01T00:00:00Z"
        		)));

        metadata = findById(id);
    	
        Content updated = metadata.getValue(new ParametizedType<>());

        assertEquals("Task #2", updated.getValue("name"));
        assertEquals("ACTIVE", updated.getValue("status"));
        assertEquals(created.getValue("created_at"), updated.getValue("created_at"));
        assertNotEquals("2000-01-01T00:00:00Z", updated.getValue("updated_at"));
    }
    
    void load(String source) throws IOException {
    	schema = SchemaTestTool.loadSchema(source);
    	
    	createExecutor = PipeTestTool.executor(schema, "CREATE");
        updateExecutor = PipeTestTool.executor(schema, "UPDATE");
        updateByIdExecutor = PipeTestTool.executor(schema, "UPDATE_BY_ID");
        findExecutor = PipeTestTool.executor(schema, "FIND");
        findByIdExecutor = PipeTestTool.executor(schema, "FIND_BY_ID");
        deleteExecutor = PipeTestTool.executor(schema, "DELETE");
        deleteByIdExecutor = PipeTestTool.executor(schema, "DELETE_BY_ID");
    }
    
    private SimpleReactiveSingler<ContentDefinition> singler(List<String> command, String method,
            Map<String, String> params, ContentDefinition content) {

        ExecutionMetadata metadata = ExecutionMetadata.empty(command, method);

        metadata.setInputMetadata(new InputMetadata(command, method, params, Map.of()));

        return new SimpleReactiveSingler<>(meta -> metadata)
                .then(new SimpleReactiveSingler.SimpleReactiveBuilder().build(content));
    }

    private ExecutionMetadata create(String name) {
        Content content = new Content(Map.of(
        		"name", name,
                "description", "Description",
                "subtasks", List.of()
                ));

        ExecutionMetadata execMetadata = PipeTestTool.create(name, content, COLLECTION, createExecutor);
        
        if(execMetadata.getError() instanceof FlowException ex) {
    		throw ex;
    	}else if(execMetadata.getError() != null) {
    		throw new RuntimeException(execMetadata.getError());
    	}
        
        assertEquals(201, execMetadata.getOutputMetadata().getStatus());
        
        return execMetadata;
    }

    private ExecutionMetadata findById(String id) {
        ExecutionMetadata execMetadata = PipeTestTool.findById(id, COLLECTION, findByIdExecutor);
        
        if(execMetadata.getError() instanceof FlowException ex) {
    		throw ex;
    	}else if(execMetadata.getError() != null) {
    		throw new RuntimeException(execMetadata.getError());
    	}
        
        assertEquals(200, execMetadata.getOutputMetadata().getStatus());
        
        return execMetadata;
    }

    private ExecutionMetadata find(Map<String, String> params) {
        ExecutionMetadata execMetadata = PipeTestTool.find(params, COLLECTION, findExecutor);
        
        if(execMetadata.getError() instanceof FlowException ex) {
    		throw ex;
    	}else if(execMetadata.getError() != null) {
    		throw new RuntimeException(execMetadata.getError());
    	}
     
        assertEquals(200, execMetadata.getOutputMetadata().getStatus());
        
        return execMetadata;
    }

    private ExecutionMetadata updateById(String id, ContentDefinition content) {
        ExecutionMetadata execMetadata = PipeTestTool.updateById(id, content, COLLECTION, updateByIdExecutor);
        
        if(execMetadata.getError() instanceof FlowException ex) {
    		throw ex;
    	}else if(execMetadata.getError() != null) {
    		throw new RuntimeException(execMetadata.getError());
    	}
        
        assertEquals(200, execMetadata.getOutputMetadata().getStatus());
        
        return execMetadata;
    }
    
    private ExecutionMetadata delete(Map<String, String> params) {
        ExecutionMetadata execMetadata = PipeTestTool.delete(params, COLLECTION, deleteExecutor);
        
        if(execMetadata.getError() instanceof FlowException ex) {
    		throw ex;
    	}else if(execMetadata.getError() != null) {
    		throw new RuntimeException(execMetadata.getError());
    	}
        
        assertEquals(204, execMetadata.getOutputMetadata().getStatus());
        
        return execMetadata;
    }

    private ExecutionMetadata deleteById(String id) {
        ExecutionMetadata execMetadata = PipeTestTool.deleteById(id, COLLECTION, deleteByIdExecutor);
        
        if(execMetadata.getError() instanceof FlowException ex) {
    		throw ex;
    	}else if(execMetadata.getError() != null) {
    		throw new RuntimeException(execMetadata.getError());
    	}
        
        assertEquals(204, execMetadata.getOutputMetadata().getStatus());
        
        return execMetadata;
    }

    private UpdateContent updateContent(Map<String, Object> values) {
        UpdateContent update = new UpdateContent();
        update.rebuild(new Content(values));

        return update;
    }
}