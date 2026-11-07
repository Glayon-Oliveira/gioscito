package com.lmlasmo.gioscito.core.schema;

import lombok.Getter;

@Getter
public class IDField extends SystemField {
	
	private String name = "id";

	@Override
	public Object parse(Object value) {
		return value.toString();
	}

}
