package com.lmlasmo.gioscito.core.schema;

import com.lmlasmo.gioscito.core.schema.model.FieldType;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ArrayType implements FieldType {
	
	private final String name = "array";
	@NonNull private final FieldType subType;

}
