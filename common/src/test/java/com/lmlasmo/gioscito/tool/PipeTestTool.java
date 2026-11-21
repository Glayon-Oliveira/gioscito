package com.lmlasmo.gioscito.tool;

import static com.lmlasmo.gioscito.tool.ContextTestTool.CONTEXT;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;

import com.lmlasmo.gioscito.core.flow.FlowException;
import com.lmlasmo.gioscito.core.flow.InputMetadata;
import com.lmlasmo.gioscito.core.flow.PipeExecutor;
import com.lmlasmo.gioscito.core.flow.PipeExecutorAssembler;
import com.lmlasmo.gioscito.core.flow.ReactivePublisher;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveStream;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.flow.ExecutionMetadata;
import com.lmlasmo.gioscito.flow.ExecutionPipe;
import com.lmlasmo.gioscito.flow.SimpleReactiveSingler;
import com.lmlasmo.gioscito.flow.SimpleReactiveSingler.SimpleReactiveBuilder;
import com.lmlasmo.gioscito.flow.SimpleReactiveStream;

@SuppressWarnings({ "unchecked", "rawtypes" })
public class PipeTestTool {

	public static PipeExecutor executor(FullSchema schema, String pipeName) {
		PipeExecutorAssembler assembler = new PipeExecutorAssembler(CONTEXT);
		
		return assembler.assembler(
				schema,
				schema.getPipes()
					.stream()
					.filter(p -> p.getName().equals(pipeName))
					.findFirst()
					.get()
				);
	}
	
	public static ExecutionMetadata exec(PipeExecutor executor, ContentDefinition content, List<String> command, String method) {
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>(
    			meta -> ExecutionMetadata.empty(command, method)
    		)
			.then(content != null
				? new SimpleReactiveBuilder().build(content)
				: new SimpleReactiveBuilder().empty());
		
		ReactivePublisher<? extends ContentDefinition> publisher = executor.exec(singler);
		
		ExecutionPipe pipe = null;
		
		if(publisher instanceof ReactiveSingler) {
			SimpleReactiveSingler<ContentDefinition> result = (SimpleReactiveSingler<ContentDefinition>) publisher;
			
			pipe = result.getPipe();
		}else {
			SimpleReactiveSingler<List<ContentDefinition>> result = (SimpleReactiveSingler<List<ContentDefinition>>)
					((SimpleReactiveStream<ContentDefinition>) publisher).toSingler();
			
			pipe = result.getPipe();
		}
		
		ExecutionMetadata execMetadata = pipe.applySafe(ExecutionMetadata.empty());
        
        if(execMetadata.getError() instanceof FlowException ex) {
    		throw ex;
    	}else if(execMetadata.getError() != null) {
    		throw new RuntimeException(execMetadata.getError());
    	}
        
        return execMetadata;
	}
	
	public static ExecutionMetadata exec(FullSchema schema, String pipeName, ContentDefinition content, List<String> command, String method) {
		PipeExecutor executor = executor(schema, pipeName);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>(
    			meta -> ExecutionMetadata.empty(command, method)
    		)
    		.then(content != null
    				? new SimpleReactiveBuilder().build(content)
    				: new SimpleReactiveBuilder().empty());
		
		ReactivePublisher<? extends ContentDefinition> publisher = executor.exec(singler);
		
		ExecutionPipe pipe = null;
		
		if(publisher instanceof ReactiveSingler) {
			SimpleReactiveSingler<ContentDefinition> result = (SimpleReactiveSingler<ContentDefinition>) publisher;
			
			pipe = result.getPipe();
		}else {
			SimpleReactiveSingler<List<ContentDefinition>> result = (SimpleReactiveSingler<List<ContentDefinition>>)
					((SimpleReactiveStream<ContentDefinition>) publisher).toSingler();
			
			pipe = result.getPipe();
		}
		
		ExecutionMetadata execMetadata = pipe.applySafe(ExecutionMetadata.empty());
        
        if(execMetadata.getError() instanceof FlowException ex) {
    		throw ex;
    	}else if(execMetadata.getError() != null) {
    		throw new RuntimeException(execMetadata.getError());
    	}
        
        return execMetadata;
	}
	
	public static SimpleReactiveSingler<ContentDefinition> singler(List<String> command, String method,
            Map<String, String> params, ContentDefinition content) {

        ExecutionMetadata metadata = ExecutionMetadata.empty(command, method);

        metadata.setInputMetadata(new InputMetadata(command, method, params, Map.of()));

        return new SimpleReactiveSingler<>(meta -> metadata)
                .then(new SimpleReactiveSingler.SimpleReactiveBuilder().build(content));
    }

	public static ExecutionMetadata create(String name, Content content, String collection, PipeExecutor executor) {
        SimpleReactiveSingler<ContentDefinition> result = (SimpleReactiveSingler<ContentDefinition>)
        		executor.exec(singler(List.of(collection), "POST", Map.of(), content));
        
        ExecutionPipe pipe = result.getPipe();
        ExecutionMetadata execMetadata = pipe.applySafe(ExecutionMetadata.empty());
        
        if(execMetadata.getError() instanceof FlowException ex) {
    		throw ex;
    	}else if(execMetadata.getError() != null) {
    		throw new RuntimeException(execMetadata.getError());
    	}
        
        assertEquals(201, execMetadata.getOutputMetadata().getStatus());
        
        return execMetadata;
    }

    public static ExecutionMetadata findById(String id, String collection, PipeExecutor executor) {
        SimpleReactiveSingler<ContentDefinition> result = (SimpleReactiveSingler<ContentDefinition>)
        		executor.exec(singler(List.of(collection, id), "GET", Map.of(), null));

        ExecutionPipe pipe = result.getPipe();
        ExecutionMetadata execMetadata = pipe.applySafe(ExecutionMetadata.empty());
        
        if(execMetadata.getError() instanceof FlowException ex) {
    		throw ex;
    	}else if(execMetadata.getError() != null) {
    		throw new RuntimeException(execMetadata.getError());
    	}
        
        assertEquals(200, execMetadata.getOutputMetadata().getStatus());
        
        return execMetadata;
    }

    public static ExecutionMetadata find(Map<String, String> params, String collection, PipeExecutor executor) {
        SimpleReactiveSingler<ContentDefinition> result = (SimpleReactiveSingler<ContentDefinition>)
        		((ReactiveStream)
        				executor.exec(singler(List.of(collection), "GET", params, null))
        			).toSingler();

        ExecutionPipe pipe = result.getPipe();
        ExecutionMetadata execMetadata = pipe.applySafe(ExecutionMetadata.empty());
        
        if(execMetadata.getError() instanceof FlowException ex) {
    		throw ex;
    	}else if(execMetadata.getError() != null) {
    		throw new RuntimeException(execMetadata.getError());
    	}
     
        assertEquals(200, execMetadata.getOutputMetadata().getStatus());
        
        return execMetadata;
    }

    public static ExecutionMetadata updateById(String id, ContentDefinition content, String collection, PipeExecutor executor) {
    	SimpleReactiveSingler<ContentDefinition> result = (SimpleReactiveSingler<ContentDefinition>)
    			executor.exec(singler(List.of(collection, id), "PUT", Map.of(), content));
    	
    	ExecutionPipe pipe = result.getPipe();
        ExecutionMetadata execMetadata = pipe.applySafe(ExecutionMetadata.empty());
        
        if(execMetadata.getError() instanceof FlowException ex) {
    		throw ex;
    	}else if(execMetadata.getError() != null) {
    		throw new RuntimeException(execMetadata.getError());
    	}
        
        assertEquals(200, execMetadata.getOutputMetadata().getStatus());
        
        return execMetadata;
    }
    
    public static ExecutionMetadata delete(Map<String, String> params, String collection, PipeExecutor executor) {
        SimpleReactiveSingler<ContentDefinition> result = (SimpleReactiveSingler<ContentDefinition>)
        		executor.exec(singler(List.of(collection), "DELETE", params, null));

        ExecutionPipe pipe = result.getPipe();
        ExecutionMetadata execMetadata = pipe.applySafe(ExecutionMetadata.empty());
        
        if(execMetadata.getError() instanceof FlowException ex) {
    		throw ex;
    	}else if(execMetadata.getError() != null) {
    		throw new RuntimeException(execMetadata.getError());
    	}
     
        assertEquals(204, execMetadata.getOutputMetadata().getStatus());
        
        return execMetadata;
    }

	public static ExecutionMetadata deleteById(String id, String collection, PipeExecutor executor) {
    	SimpleReactiveSingler<ContentDefinition> result = (SimpleReactiveSingler<ContentDefinition>)
    			executor.exec(singler(List.of(collection, id), "DELETE", Map.of(), null));
    	
    	ExecutionPipe pipe = result.getPipe();
        ExecutionMetadata execMetadata = pipe.applySafe(ExecutionMetadata.empty());
        
        if(execMetadata.getError() instanceof FlowException ex) {
    		throw ex;
    	}else if(execMetadata.getError() != null) {
    		throw new RuntimeException(execMetadata.getError());
    	}
        
        assertEquals(204, execMetadata.getOutputMetadata().getStatus());
        
        return execMetadata;
    }
	
}
