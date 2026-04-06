package com.lmlasmo.gioscito.core.scheme.compiler.parser;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;

public interface FieldPropertyParser extends ComponentParser<FieldPropertyParserResult<? extends FieldProperty>> {
	
	public default boolean supports(FieldType type) {
		Set<Class<? extends FieldType>> supported = supportedTypes();
		
		if(supported.isEmpty()) return true;
		
		return supported.stream()
				.anyMatch(type.getClass()::isInstance);
	}
	
	public Set<Class<? extends FieldType>> supportedTypes();
	
}
