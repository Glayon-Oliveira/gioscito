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
public class CollectionScheme {
		
	@NonNull private String name;
	@NonNull private Set<FieldScheme> fields;
	@NonNull private Set<CollectionAttribute> attributes;
	
}
