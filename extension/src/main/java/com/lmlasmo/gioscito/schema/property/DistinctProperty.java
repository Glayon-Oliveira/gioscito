package com.lmlasmo.gioscito.schema.property;

import com.lmlasmo.gioscito.core.schema.model.FieldProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DistinctProperty implements FieldProperty {

	private final String name = "disting";
	
	private boolean active;
	
}
