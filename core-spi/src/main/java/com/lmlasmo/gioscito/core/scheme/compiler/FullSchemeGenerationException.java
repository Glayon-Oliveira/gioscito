package com.lmlasmo.gioscito.core.scheme.compiler;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.CollectionSchemeParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.ComponentParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldSchemeParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.ResourcePropertyParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.ResourceSchemeParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.StructSchemeParserResult;

import lombok.Getter;
import lombok.NonNull;

@Getter
public class FullSchemeGenerationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private Set<CollectionSchemeParserResult> collectionFailures;
    private Set<StructSchemeParserResult> structFailures;
    private Set<ResourceSchemeParserResult> resourceFailures;

    public FullSchemeGenerationException(
            @NonNull Set<CollectionSchemeParserResult> collectionsResults,
            @NonNull Set<StructSchemeParserResult> structResults,
            @NonNull Set<ResourceSchemeParserResult> resourceResults
            ) {
        super(buildMessage(collectionsResults, structResults, resourceResults));

        this.collectionFailures = filterCollectionFailures(collectionsResults);
        this.structFailures = filterStructFailures(structResults);
        this.resourceFailures = filterResourceFailures(resourceResults);
    }

    private static String buildMessage(
            Set<CollectionSchemeParserResult> collectionsResults,
            Set<StructSchemeParserResult> structResults,
            Set<ResourceSchemeParserResult> resourceResults
            ) {
        StringBuilder strBuilder = new StringBuilder("Failed FullScheme generation:\n");

        filterCollectionFailures(collectionsResults)
                .forEach(c -> {
                	strBuilder.append("\tFailed CollectionScheme '%s':\n".formatted(c.getName()));
                    appendFieldErrors(strBuilder, c.getFields());
                });

        filterStructFailures(structResults)
                .forEach(s -> {
                	strBuilder.append("\tFailed StructScheme '%s':\n".formatted(s.getName()));
                    appendFieldErrors(strBuilder, s.getFields());
                });

        filterResourceFailures(resourceResults)
                .forEach(r -> {
                	strBuilder.append("\tFailed ResourceScheme '%s':\n".formatted(r.getName()));

                    r.getProperties().stream()
                    .filter(ResourcePropertyParserResult::isFailure)
                    .forEach(p -> appendComponentError(strBuilder, p.getError()));
                });

        return strBuilder.toString();
    }

    private static Set<CollectionSchemeParserResult> filterCollectionFailures(Set<CollectionSchemeParserResult> collections) {
        return collections.stream()
        		.filter(CollectionSchemeParserResult::isFailure)
                .collect(Collectors.toUnmodifiableSet());
    }

    private static Set<StructSchemeParserResult> filterStructFailures(Set<StructSchemeParserResult> structs) {
        return structs.stream()
                .filter(StructSchemeParserResult::isFailure)
                .collect(Collectors.toUnmodifiableSet());
    }

    private static Set<ResourceSchemeParserResult> filterResourceFailures(Set<ResourceSchemeParserResult> resources) {
        return resources.stream()
                .filter(ResourceSchemeParserResult::isFailure)
                .collect(Collectors.toUnmodifiableSet());
    }

    private static void appendFieldErrors(StringBuilder strBuilder, Set<FieldSchemeParserResult> fields) {
        fields.stream()
        .filter(FieldSchemeParserResult::isFailure)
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
        	strBuilder.append("%stMessage: %s\n".formatted(tabPrefix, err.getMessage()));
        }
    }
    
}