package com.lmlasmo.gioscito.core.scheme.compiler.parser;

import com.lmlasmo.gioscito.core.scheme.model.impl.StructReferenceType;

public final class StructReferenceTypeParser implements ComponentParser<ComponentParserResult<StructReferenceType>> {
	
	@Override
	public boolean matcher(String key) {
		return key.startsWith("struct:");
	}

	@Override
	public FieldTypeParserResult<StructReferenceType> parse(Object value) {
		String structName = value.toString().replaceFirst("struct:", "").trim();
		
		if(structName.isBlank()) {
			ComponentParserError error = new ComponentParserError("Struct reference", "The struct name cannot be empty");
			return new FieldTypeParserResult<>(error);
		}
		
		return new FieldTypeParserResult<>(new StructReferenceType(structName));
	}

}