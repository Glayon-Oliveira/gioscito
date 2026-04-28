package com.lmlasmo.gioscito.core.schema.model;

import java.util.Set;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@ToString
@EqualsAndHashCode
@Getter
@RequiredArgsConstructor
public class CollectionSchema {
		
	@NonNull private String name;
	@NonNull private Set<FieldSchema> fields;
	@NonNull private Set<CollectionAttribute> attributes;
	
}
