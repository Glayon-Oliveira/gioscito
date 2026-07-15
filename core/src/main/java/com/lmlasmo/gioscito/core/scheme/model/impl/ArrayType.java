package com.lmlasmo.gioscito.core.scheme.model.impl;

import com.lmlasmo.gioscito.core.scheme.model.FieldType;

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
