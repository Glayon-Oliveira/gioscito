package com.lmlasmo.gioscito.scheme.constraint;

import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class NotNullConstraint implements FieldConstraint {
	
	private final String name = "not_null";
	
	private boolean active;

}
