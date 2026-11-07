package com.lmlasmo.gioscito.core.schema;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class StructType implements FieldType {

	private final String name = "struct";
	@NonNull private StructSchema structSchema;
	
}
