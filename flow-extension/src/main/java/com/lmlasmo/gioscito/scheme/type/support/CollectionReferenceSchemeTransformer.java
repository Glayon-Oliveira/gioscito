package com.lmlasmo.gioscito.scheme.type.support;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformer;
import com.lmlasmo.gioscito.core.scheme.model.CollectionAttribute;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.scheme.property.CascadeDeleteProperty;
import com.lmlasmo.gioscito.scheme.type.CollectionReferenceType;
import com.lmlasmo.gioscito.scheme.type.CollectionReferenceType.References;
import com.lmlasmo.gioscito.scheme.util.ExtractHelper;

public class CollectionReferenceSchemeTransformer implements ComponentTransformer {

	@Override
	public FullScheme transform(FullScheme scheme) {
		Set<CollectionScheme> collections = new HashSet<>();
		
		Map<String, Map<String, CascadeDeleteProperty>> collectionReferencePaths = new HashMap<>();
		
		for(CollectionScheme collection: scheme.getCollections()) {
			collection.getFields()
					.forEach(f -> {
						FieldType type = f.getType();
						
						if(f.getType() instanceof ArrayType array) {
							type = array.getSubType();
						}
						
						if(type instanceof CollectionReferenceType referenceType) {
							String collectionName = referenceType.getCollectionName();
							
							Map<String, CascadeDeleteProperty> paths = collectionReferencePaths.computeIfAbsent(collectionName, k -> new HashMap<>());
							
							CascadeDeleteProperty cascade = ExtractHelper.extractProperty(f, CascadeDeleteProperty.class)
									.orElse(new CascadeDeleteProperty(false));
							
							paths.put(String.join(".", collection.getName(), f.getName()), cascade);
							
							collectionReferencePaths.putIfAbsent(collectionName, paths);
						}
					});
		}
		
		for(CollectionScheme collection: scheme.getCollections()) {
			if(collectionReferencePaths.containsKey(collection.getName())) {
				References references = new References(collectionReferencePaths.get(collection.getName()));
				
				Set<CollectionAttribute> attrs = new HashSet<>();
				attrs.add(references);
				
				collection.getAttributes()
				.stream()
				.filter(atr -> !(atr instanceof References))
				.forEach(attrs::add);
				
				collection = new CollectionScheme(collection.getName(), collection.getFields(), attrs);
			}
			
			collections.add(collection);
		}
		
		
		return new FullScheme(collections, scheme.getStructs(), scheme.getResources());
	}
	
}