package com.lmlasmo.gioscito.template;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.lmlasmo.gioscito.core.flow.FlowException;
import com.lmlasmo.gioscito.core.flow.PipeExecutor;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.flow.ExecutionMetadata;
import com.lmlasmo.gioscito.tool.ContextTestTool;
import com.lmlasmo.gioscito.tool.PipeTestTool;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

@TestInstance(Lifecycle.PER_CLASS)
public class StatusTemplateTest {

    private FullSchema schema;
    private PipeExecutor createExecutor;
    private PipeExecutor noContentExecutor;
    private PipeExecutor noContentEmptyExecutor;
    private PipeExecutor okErrorExecutor;
    
    @BeforeAll
    void setup() throws IOException {
    	schema = SchemaTestTool.loadSchema("/schema/pipe/status-test-pipe.yaml");
    	
    	createExecutor = PipeTestTool.executor(schema, "create");
    	noContentExecutor = PipeTestTool.executor(schema, "no_content");
        noContentEmptyExecutor = PipeTestTool.executor(schema, "no_content_when_empty");
        okErrorExecutor = PipeTestTool.executor(schema, "ok_when_error");
    }
    
    @AfterEach
    void down() {
    	ContextTestTool.clearRepository();
    }
    
    @Test
    void shouldReturnNoContentStatus() {
    	PipeTestTool.exec(createExecutor, new Content(Map.of()), List.of("create"), "POST");
    	PipeTestTool.exec(noContentExecutor, null, List.of("no", "content"), "GET");
    	
    	ExecutionMetadata metadata = PipeTestTool.exec(noContentExecutor, null, List.of("no", "content"), "GET");
    	
    	assertEquals(204, metadata.getOutputMetadata().getStatus());
    }
    
    @Test
    void shouldReturnNoContentStatusWhenEmpty() {
    	ExecutionMetadata metadata = PipeTestTool.exec(noContentEmptyExecutor, null, List.of("no", "content", "empty"), "GET");
    	
    	assertEquals(204, metadata.getOutputMetadata().getStatus());
    }
    
    @Test
    void shouldModifyErrorStatusToOk() {
    	assertEquals(200,
    			assertThrows(FlowException.class, () -> 
    				PipeTestTool.exec(okErrorExecutor, null, List.of("ok", "error", UUID.randomUUID().toString()), "GET")
    				).getHttpStatus()
    			);
    }
	
}
