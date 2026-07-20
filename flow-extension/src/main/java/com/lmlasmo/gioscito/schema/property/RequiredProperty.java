package com.lmlasmo.gioscito.schema.property;

import com.lmlasmo.gioscito.core.schema.model.FieldProperty;

import lombok.Getter;

@Getter
public class RequiredProperty implements FieldProperty {

	private final String name = "required";

}
