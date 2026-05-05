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
public class FullSchema {

	@NonNull private Set<CollectionSchema> collections;
	@NonNull private Set<StructSchema> structs;
	@NonNull private Set<ResourceSchema> resources;
	
}
