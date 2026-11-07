package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.core.schema.FieldType;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@EqualsAndHashCode
@Getter
public class IntegerType implements FieldType {

	private final String name = "integer";
	
}
