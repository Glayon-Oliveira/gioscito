package com.lmlasmo.gioscito.schema.type;

import java.util.Map;

import com.lmlasmo.gioscito.core.schema.model.CollectionAttribute;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.property.CascadeDeleteProperty;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class CollectionReferenceType implements FieldType {

	private final String name = "collection_reference";
	
	@NonNull private String collectionName;
	
	
	@Getter
	@RequiredArgsConstructor
	public static class References implements CollectionAttribute {
		
		private final String name = "collection_reference";
		
		@NonNull private Map<String, CascadeDeleteProperty> referencePaths;
		
	}
	
}
