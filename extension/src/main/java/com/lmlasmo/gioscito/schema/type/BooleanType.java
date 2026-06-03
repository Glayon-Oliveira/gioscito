package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.core.schema.model.FieldType;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class BooleanType implements FieldType {

	private final String name = "boolean"; 
	
}
