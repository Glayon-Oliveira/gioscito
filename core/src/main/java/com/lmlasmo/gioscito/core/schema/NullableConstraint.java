package com.lmlasmo.gioscito.core.schema;

import lombok.Getter;

@Getter
public class NullableConstraint implements FieldConstraint {

	private final String name = "nullable";
	private final boolean nullable;
	
	public NullableConstraint(boolean nullable) {
		this.nullable = nullable;
	}
	
}
