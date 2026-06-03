package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.core.schema.model.FieldType;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class StructReferenceType implements FieldType {

	private final String name = "struct-reference";
	@NonNull private final String structName;
	
}
