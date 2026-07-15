package com.lmlasmo.gioscito.core.schema;

import com.lmlasmo.gioscito.core.schema.model.FieldType;

import lombok.Getter;
import lombok.NonNull;

@Getter
public final class ArrayType implements FieldType {
	
	private final String name = "array";
	private final FieldType subType;
	
	public ArrayType(@NonNull FieldType subType) {
		if(subType instanceof ArrayType) {
			throw new IllegalArgumentException("ArrayType cannot be subtype");
		}
		
		this.subType = subType;
	}

}
