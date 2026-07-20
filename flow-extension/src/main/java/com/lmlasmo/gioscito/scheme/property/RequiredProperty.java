package com.lmlasmo.gioscito.scheme.property;

import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;

import lombok.Getter;

@Getter
public class RequiredProperty implements FieldProperty {

	private final String name = "required";

}
