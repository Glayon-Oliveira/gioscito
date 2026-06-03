package com.lmlasmo.gioscito.scheme.property;

import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DistinctProperty implements FieldProperty {

	private final String name = "disting";
	
	private boolean active;
	
}
