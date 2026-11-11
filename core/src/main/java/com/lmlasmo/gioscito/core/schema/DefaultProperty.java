package com.lmlasmo.gioscito.core.schema;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class DefaultProperty implements FieldProperty {

	private final String name = "default";
	
	@NonNull
	private DefaultPropertyOption option;

}
