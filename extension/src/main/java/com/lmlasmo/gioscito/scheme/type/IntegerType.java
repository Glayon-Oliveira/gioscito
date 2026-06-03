package com.lmlasmo.gioscito.scheme.type;

import com.lmlasmo.gioscito.core.scheme.model.FieldType;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@EqualsAndHashCode
@Getter
public class IntegerType implements FieldType {

	private final String name = "integer";
	
}
