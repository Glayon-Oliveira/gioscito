package com.lmlasmo.gioscito.core.schema;

import java.util.Set;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

@ToString
@EqualsAndHashCode(callSuper = true)
@Getter
public class CollectionSchema extends StructSchema {
		
	private Set<CollectionAttribute> attributes;
	
	public CollectionSchema(@NonNull String name, @NonNull Set<FieldSchema> fields, @NonNull Set<CollectionAttribute> attributes) {
		super(name, fields);
		this.attributes = attributes;
	}
	
}
