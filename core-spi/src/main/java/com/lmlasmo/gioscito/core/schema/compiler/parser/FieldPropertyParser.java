package com.lmlasmo.gioscito.core.schema.compiler.parser;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.model.FieldProperty;
import com.lmlasmo.gioscito.core.schema.model.FieldType;

public interface FieldPropertyParser extends ComponentParser<FieldPropertyParserResult<? extends FieldProperty>> {
	
	public default boolean supports(FieldType type) {
		Set<Class<? extends FieldType>> supported = supportedTypes();
		
		if(supported.isEmpty()) return true;
		
		return supported.stream()
				.anyMatch(ft -> ft.isInstance(type));
	}
	
	public Set<Class<? extends FieldType>> supportedTypes();
	
}
