package com.lmlasmo.gioscito.schema.property;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UpdatedProperty extends RequiredProperty {

	private final String name = "updated";
	private boolean active;
	
}
