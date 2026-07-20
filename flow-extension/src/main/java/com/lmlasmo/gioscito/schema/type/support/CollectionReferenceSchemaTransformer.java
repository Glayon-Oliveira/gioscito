package com.lmlasmo.gioscito.schema.type.support;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformer;
import com.lmlasmo.gioscito.core.schema.model.CollectionAttribute;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.schema.property.CascadeDeleteProperty;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType.References;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;

public class CollectionReferenceSchemaTransformer implements ComponentTransformer {

	@Override
	public FullSchema transform(FullSchema schema) {
		Set<CollectionSchema> collections = new HashSet<>();
		
		Map<String, Map<String, CascadeDeleteProperty>> collectionReferencePaths = new HashMap<>();
		
		for(CollectionSchema collection: schema.getCollections()) {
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
		
		for(CollectionSchema collection: schema.getCollections()) {
			if(collectionReferencePaths.containsKey(collection.getName())) {
				References references = new References(collectionReferencePaths.get(collection.getName()));
				
				Set<CollectionAttribute> attrs = new HashSet<>();
				attrs.add(references);
				
				collection.getAttributes()
				.stream()
				.filter(atr -> !(atr instanceof References))
				.forEach(attrs::add);
				
				collection = new CollectionSchema(collection.getName(), collection.getFields(), attrs);
			}
			
			collections.add(collection);
		}
		
		
		return new FullSchema(collections, schema.getStructs(), schema.getResources());
	}
	
}