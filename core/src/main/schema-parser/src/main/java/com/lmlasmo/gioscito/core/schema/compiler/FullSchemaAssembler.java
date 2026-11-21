package com.lmlasmo.gioscito.core.schema.compiler;

import static com.lmlasmo.gioscito.core.schema.compiler.PipeComponentResult.fail;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.ResourceSchema;
import com.lmlasmo.gioscito.core.schema.StructSchema;
import com.lmlasmo.gioscito.core.schema.compiler.parser.CollectionSchemaParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceSchemaParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.StructSchemaParserResult;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@SuppressWarnings("unchecked")
public class FullSchemaAssembler {

	public static final String COMPONENT_NAMING_REGEX = "^(?=.*\\p{L})[\\p{L}0-9_-]+$";
	
	@NonNull private CollectionSchemaAssembler collectionAssembler;
	@NonNull private StructSchemaAssembler structAssembler;
	@NonNull private ResourceSchemaAssembler resourceAssembler;
	@NonNull private PipeAssembler pipeAssembler; 
	
	public FullSchemaAssembler(@NonNull GioscitoContext context) {
		this(
			new CollectionSchemaAssembler(context),
			new StructSchemaAssembler(context),
			new ResourceSchemaAssembler(context),
			new PipeAssembler(context)
		);
	}
	
	public FullSchema assemble(@NonNull Map<String, Object> roughSchema) {
		Map<String, Object> collectionMap = (Map<String, Object>) roughSchema.remove("collections");
		Map<String, Object> structMap = (Map<String, Object>) roughSchema.remove("structs");
		
		Set<CollectionSchemaParserResult> collections = new LinkedHashSet<>();
		Set<StructSchemaParserResult> structs = new LinkedHashSet<>();
		Set<ResourceSchemaParserResult> resources = new LinkedHashSet<>();
		Set<PipeComponentResult<PipeSchema>> pipes = new LinkedHashSet<>();
		
		try {
			if(collectionMap != null) {
				collections.addAll(resolveCollections(collectionMap));
			}
			
			if(structs != null) {
				structs.addAll(resolveStructs(structMap));
			}
			
			resources.addAll(resolveResources(roughSchema));
			pipes.addAll(resolvePipes(roughSchema));
		}catch(Exception e) {
			throw new RuntimeException("Failed parse FullSchema", e);
		}
		
		return resolve(collections, structs, resources, pipes);
	}
	
	private FullSchema resolve(Set<CollectionSchemaParserResult> collectionsResults, 
			Set<StructSchemaParserResult> structsResults, 
			Set<ResourceSchemaParserResult> resourcesResults,
			Set<PipeComponentResult<PipeSchema>> pipeResults) {
		
		Set<CollectionSchema> collections = collectionsResults.stream()
				.filter(CollectionSchemaParserResult::isSuccessful)
				.map(CollectionSchemaParserResult::get)
				.collect(Collectors.toUnmodifiableSet());
		
		Set<StructSchema> structs = structsResults.stream()
				.filter(StructSchemaParserResult::isSuccessful)
				.map(StructSchemaParserResult::get)
				.collect(Collectors.toUnmodifiableSet());
		
		Set<ResourceSchema> resources = resourcesResults.stream()
				.filter(ResourceSchemaParserResult::isSuccessful)
				.map(ResourceSchemaParserResult::get)
				.collect(Collectors.toUnmodifiableSet());
		
		Set<PipeSchema> pipes = pipeResults.stream()
				.filter(PipeComponentResult::isSuccessful)
				.map(r -> r.getValue())
				.collect(Collectors.toUnmodifiableSet());
		
		if(
			collections.size() != collectionsResults.size() || 
			structs.size() != structsResults.size() ||
			resources.size() != resourcesResults.size() ||
			pipes.size() != pipeResults.size()
			) {
			throw new FullSchemaGenerationException(collectionsResults, structsResults, resourcesResults, pipeResults);
		}
		
		return new FullSchema(collections, structs, resources, pipes);
	}
	
	private Set<CollectionSchemaParserResult> resolveCollections(Map<String, Object> collectionMap) {
		if(collectionMap == null) return Set.of();
		
		Set<CollectionSchemaParserResult> results = new LinkedHashSet<>();
		
		collectionMap.forEach((k, v) -> {
			if(v instanceof Map<?,?> map) {
				CollectionSchemaParserResult result = collectionAssembler.assemble(k, (Map<String, Object>) map);
				
				results.add(result);
			}else {
				throw new RuntimeException("Expected a map type");
			}
		});
		
		return results;
	}
	
	private Set<StructSchemaParserResult> resolveStructs(Map<String, Object> structMap) {
		if(structMap == null) return Set.of();
		
		Set<StructSchemaParserResult> structs = new LinkedHashSet<>();
		
		structMap.forEach((k, v) -> {
			if(v instanceof Map<?,?> map) {
				StructSchemaParserResult struct = structAssembler.assemble(k, (Map<String, Object>) map);
				
				structs.add(struct);
			}else {
				throw new RuntimeException("Expected a map type");
			}
		});
		
		return structs;
	}
	
	private Set<ResourceSchemaParserResult> resolveResources(Map<String, Object> roughSchemaMap) {
		Set<ResourceSchemaParserResult> resources = new LinkedHashSet<>();
		
		roughSchemaMap.forEach((k,v) -> {
			if(k.equals("pipe")) {
				return;
			}
			
			ResourceSchemaParserResult resource = resourceAssembler.assemble(k, v);
			
			resources.add(resource);
		});
		
		return resources;
	}
	
	private Set<PipeComponentResult<PipeSchema>> resolvePipes(Map<String, Object> roughSchemaMap) {
		Set<PipeComponentResult<PipeSchema>> pipes = new LinkedHashSet<>();
		
		if(!roughSchemaMap.containsKey("pipe")) {
			return pipes;
		}
		
		Object value = roughSchemaMap.remove("pipe");
		
		if(value instanceof Map<?,?> pipeMap) {
			pipeMap.forEach((k, v) -> {
				if(v instanceof Map<?,?> map) {
					PipeComponentResult<PipeSchema> pipe = pipeAssembler.assemble(k.toString(), (Map<String, Object>) map);
					pipes.add(pipe);
				}else {
					pipes.add(fail(new PipeComponentError(
							"Pipe - " + k.toString(),
							"Must be a values map.")
							));
				}
			});
		}else {
			pipes.add(fail(new PipeComponentError(
					"Pipe",
					"Each value of pipe must be a values map.")
					));
		}
		
		return pipes;
	}
	
}
