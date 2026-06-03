package com.lmlasmo.gioscito.schema.property.defaultproperty;

import com.lmlasmo.gioscito.core.schema.model.FieldProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@AllArgsConstructor
public class DefaultProperty implements FieldProperty {

	private final String name = "default";
	
	@NonNull
	private DefaultPropertyOption option;
	
	private boolean preValidation = true;

}
