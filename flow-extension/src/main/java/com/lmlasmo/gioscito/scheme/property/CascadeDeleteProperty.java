package com.lmlasmo.gioscito.scheme.property;

import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CascadeDeleteProperty implements FieldProperty {

	private final String name = "cascade_delete";
	
	private boolean allow = false;
	
}
