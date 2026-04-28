package com.lmlasmo.gioscito.core.scheme.model;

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
public class FullScheme {

	@NonNull private Set<CollectionScheme> collections;
	@NonNull private Set<StructScheme> structs;
	@NonNull private Set<ResourceScheme> resources;
	
}
