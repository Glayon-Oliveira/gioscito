package com.lmlasmo.gioscito.core.schema;

import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class StructType implements FieldType {

	private final String name = "struct";
	@NonNull private StructSchema structSchema;
	
}
