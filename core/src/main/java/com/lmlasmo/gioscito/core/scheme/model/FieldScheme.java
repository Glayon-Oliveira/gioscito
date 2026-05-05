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
public class FieldScheme {
	
	@NonNull private String name;
	@NonNull private FieldType type;
	@NonNull private Set<FieldProperty> properties;
	@NonNull private Set<FieldConstraint> constraints;
	
}
