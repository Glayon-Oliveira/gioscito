package com.lmlasmo.gioscito.scheme.property;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UpdatedProperty extends RequiredProperty {

	private final String name = "updated";
	private boolean active;
	
}
