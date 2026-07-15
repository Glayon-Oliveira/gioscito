package com.lmlasmo.gioscito.core.scheme.model.impl;

import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public final class StructType implements FieldType {

	private final String name = "struct";
	@NonNull private StructScheme structScheme;
	
}
