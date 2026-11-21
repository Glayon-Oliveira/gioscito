package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.compiler.parser.CollectionSchemaParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ComponentParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldSchemaParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourcePropertyParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceSchemaParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.StructSchemaParserResult;

import lombok.Getter;
import lombok.NonNull;

@Getter
public class FullSchemaGenerationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private Set<CollectionSchemaParserResult> collectionFailures;
    private Set<StructSchemaParserResult> structFailures;
    private Set<ResourceSchemaParserResult> resourceFailures;
    private Set<PipeComponentResult<PipeSchema>> pipeFailures;

    public FullSchemaGenerationException(
            @NonNull Set<CollectionSchemaParserResult> collectionsResults,
            @NonNull Set<StructSchemaParserResult> structResults,
            @NonNull Set<ResourceSchemaParserResult> resourceResults,
            @NonNull Set<PipeComponentResult<PipeSchema>> pipeFailures
            ) {
        super(buildMessage(collectionsResults, structResults, resourceResults, pipeFailures));

        this.collectionFailures = filterCollectionFailures(collectionsResults);
        this.structFailures = filterStructFailures(structResults);
        this.resourceFailures = filterResourceFailures(resourceResults);
        this.pipeFailures = pipeFailures;
    }

    private static String buildMessage(
            Set<CollectionSchemaParserResult> collectionsResults,
            Set<StructSchemaParserResult> structResults,
            Set<ResourceSchemaParserResult> resourceResults,
            Set<PipeComponentResult<PipeSchema>> pipeFailures
            ) {
        StringBuilder strBuilder = new StringBuilder("Failed FullSchema generation:\n");

        filterCollectionFailures(collectionsResults)
                .forEach(c -> {
                	strBuilder.append("\tFailed CollectionSchema '%s':\n".formatted(c.getName()));
                    appendFieldErrors(strBuilder, c.getFields());
                });

        filterStructFailures(structResults)
                .forEach(s -> {
                	strBuilder.append("\tFailed StructSchema '%s':\n".formatted(s.getName()));
                    appendFieldErrors(strBuilder, s.getFields());
                });

        filterResourceFailures(resourceResults)
                .forEach(r -> {
                	strBuilder.append("\tFailed ResourceSchema '%s':\n".formatted(r.getName()));

                    r.getProperties().stream()
                    .filter(ResourcePropertyParserResult::isFailure)
                    .forEach(p -> appendComponentError(strBuilder, p.getError()));
                });
        
        filterPipeFailures(pipeFailures)
        	.forEach(p -> {
        		strBuilder.append("\tFailed PipeSchema':\n");
        		
        		appendComponentError(2, strBuilder, p.getErrors());
        	});

        return strBuilder.toString();
    }

    private static Set<CollectionSchemaParserResult> filterCollectionFailures(Set<CollectionSchemaParserResult> collections) {
        return collections.stream()
        		.filter(CollectionSchemaParserResult::isFailure)
                .collect(Collectors.toUnmodifiableSet());
    }

    private static Set<StructSchemaParserResult> filterStructFailures(Set<StructSchemaParserResult> structs) {
        return structs.stream()
                .filter(StructSchemaParserResult::isFailure)
                .collect(Collectors.toUnmodifiableSet());
    }

    private static Set<ResourceSchemaParserResult> filterResourceFailures(Set<ResourceSchemaParserResult> resources) {
        return resources.stream()
                .filter(ResourceSchemaParserResult::isFailure)
                .collect(Collectors.toUnmodifiableSet());
    }
    
    private static Set<PipeComponentResult<PipeSchema>> filterPipeFailures(Set<PipeComponentResult<PipeSchema>> pipes) {
        return pipes.stream()
                .filter(PipeComponentResult::isFailure)
                .collect(Collectors.toUnmodifiableSet());
    }

    private static void appendFieldErrors(StringBuilder strBuilder, Set<FieldSchemaParserResult> fields) {
        fields.stream()
        .filter(FieldSchemaParserResult::isFailure)
        .forEach(f -> {
        	strBuilder.append("\t\tFailed Field '%s':\n".formatted(f.getName()));
        	
        	if (f.getType().isFailure()) {
        		appendComponentError(strBuilder, f.getType().getError());
        	}
        	
        	Stream.concat(
        			f.getProperties().stream(),
        			f.getConstraints().stream()
        		)
        	.filter(ComponentParserResult::isFailure)
        	.forEach(r -> appendComponentError(strBuilder, r.getError()));
        });
    }

    private static void appendComponentError(StringBuilder strBuilder, ComponentParserError error) {
    	boolean isNextLayer = false;
    	
        for (ComponentParserError err = error; err != null; err = err.getError()) {
        	String tabPrefix = isNextLayer ? "\t\t\t\t" : "\t\t\t";
        	
        	strBuilder.append("%sType error: %s\n".formatted(tabPrefix, err.getName()));
        	strBuilder.append("%sMessage: %s\n".formatted(tabPrefix, err.getMessage()));
        }
    }
    
    private static void appendComponentError(int tabNumber, StringBuilder strBuilder, Set<PipeComponentError> errors) {
    	String prefix = "";
    	
    	for(int cc = 0; cc < tabNumber; cc++) {
    		prefix += "\t";
    	}
    	
    	for(PipeComponentError err: errors) {
    		strBuilder.append("%sType error: %s\n".formatted(prefix, err.getName()));
        	strBuilder.append("%sMessage: %s\n".formatted(prefix, err.getMessage()));
        	
        	if(err.getErrors() != null) {
        		appendComponentError(tabNumber+1, strBuilder, err.getErrors());
        	}
    	}
    }
    
}