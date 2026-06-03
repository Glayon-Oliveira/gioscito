package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.core.schema.model.FieldType;

import lombok.Getter;

@Getter
public class EmailType implements FieldType {

	private final String name = "email";

}
