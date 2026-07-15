package com.lmlasmo.gioscito.core.scheme.model.impl;

import com.lmlasmo.gioscito.core.scheme.model.FieldType;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class StructReferenceType implements FieldType {

	private final String name = "struct-reference";
	@NonNull private final String structName;
	
}
