package com.lmlasmo.gioscito.scheme.type;

import com.lmlasmo.gioscito.core.scheme.model.FieldType;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class BooleanType implements FieldType {

	private final String name = "boolean"; 
	
}
