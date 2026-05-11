package com.lmlasmo.gioscito.core.scheme.compiler;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.CollectionSchemeParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.ResourceSchemeParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.StructSchemeParserResult;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.scheme.model.ResourceScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@SuppressWarnings("unchecked")
public class FullSchemeAssembler {

	public static final String COMPONENT_NAMING_REGEX = "^(?=.*\\p{L})[\\p{L}0-9_-]+$";
	
	@NonNull private CollectionSchemeAssembler collectionAssembler;
	@NonNull private StructSchemeAssembler structAssembler;
	@NonNull private ResourceSchemeAssembler resourceAssembler;
	
	public FullScheme assemble(@NonNull Map<String, Object> roughScheme) {
		Map<String, Object> collectionMap = (Map<String, Object>) roughScheme.remove("collections");
		Map<String, Object> structMap = (Map<String, Object>) roughScheme.remove("structs");
		
		Set<CollectionSchemeParserResult> collections = new LinkedHashSet<>();
		Set<StructSchemeParserResult> structs = new LinkedHashSet<>();
		Set<ResourceSchemeParserResult> resources = new LinkedHashSet<>();
		
		try {
			if(collectionMap != null) {
				collections.addAll(resolveCollections(collectionMap));
			}
			
			if(structs != null) {
				structs.addAll(resolveStructs(structMap));
			}
			
			resources.addAll(resolveResources(roughScheme));
		}catch(Exception e) {
			throw new RuntimeException("Failed parse FullScheme", e);
		}
		
		return resolve(collections, structs, resources);
	}
	
	private FullScheme resolve(Set<CollectionSchemeParserResult> collectionsResults, 
			Set<StructSchemeParserResult> structsResults, 
			Set<ResourceSchemeParserResult> resourcesResults) {
		
		Set<CollectionScheme> collections = collectionsResults.stream()
				.filter(CollectionSchemeParserResult::isSuccessful)
				.map(CollectionSchemeParserResult::get)
				.collect(Collectors.toUnmodifiableSet());
		
		Set<StructScheme> structs = structsResults.stream()
				.filter(StructSchemeParserResult::isSuccessful)
				.map(StructSchemeParserResult::get)
				.collect(Collectors.toUnmodifiableSet());
		
		Set<ResourceScheme> resources = resourcesResults.stream()
				.filter(ResourceSchemeParserResult::isSuccessful)
				.map(ResourceSchemeParserResult::get)
				.collect(Collectors.toUnmodifiableSet());
		
		if(
			collections.size() != collectionsResults.size() || 
			structs.size() != structsResults.size() ||
			resources.size() != resourcesResults.size()
			) {
			throw new FullSchemeGenerationException(collectionsResults, structsResults, resourcesResults);
		}
		
		return new FullScheme(collections, structs, resources);
	}
	
	private Set<CollectionSchemeParserResult> resolveCollections(Map<String, Object> collectionMap) {
		if(collectionMap == null) return Set.of();
		
		Set<CollectionSchemeParserResult> results = new LinkedHashSet<>();
		
		collectionMap.forEach((k, v) -> {
			if(v instanceof Map<?,?> map) {
				CollectionSchemeParserResult result = collectionAssembler.assemble(k, (Map<String, Object>) map);
				
				results.add(result);
			}else {
				throw new RuntimeException("Expected a map type");
			}
		});
		
		return results;
	}
	
	private Set<StructSchemeParserResult> resolveStructs(Map<String, Object> structMap) {
		if(structMap == null) return Set.of();
		
		Set<StructSchemeParserResult> structs = new LinkedHashSet<>();
		
		structMap.forEach((k, v) -> {
			if(v instanceof Map<?,?> map) {
				StructSchemeParserResult struct = structAssembler.assemble(k, (Map<String, Object>) map);
				
				structs.add(struct);
			}else {
				throw new RuntimeException("Expected a map type");
			}
		});
		
		return structs;
	}
	
	private Set<ResourceSchemeParserResult> resolveResources(Map<String, Object> roughSchemeMap) {
		Set<ResourceSchemeParserResult> resources = new LinkedHashSet<>();
		
		roughSchemeMap.forEach((k,v) -> {
			ResourceSchemeParserResult resource = resourceAssembler.resolve(k, v);
			
			resources.add(resource);
		});
		
		return resources;
	}
	
}
