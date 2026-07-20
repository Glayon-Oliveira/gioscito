package com.lmlasmo.gioscito.scheme.type;

import java.util.Map;

import com.lmlasmo.gioscito.core.scheme.model.CollectionAttribute;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.property.CascadeDeleteProperty;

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
