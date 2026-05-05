package com.lmlasmo.gioscito.core.schema.compiler.parser;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldType;

public interface FieldConstraintParser extends ComponentParser<FieldConstraintParserResult<? extends FieldConstraint>> {
		
	public default boolean supports(FieldType type) {
		Set<Class<? extends FieldType>> supported = supportedTypes();
		
		if(supported.isEmpty()) return true;
		
		return supported.stream()
				.anyMatch(ft -> ft.isInstance(type));
	}
	
	public abstract Set<Class<? extends FieldType>> supportedTypes();
	
}
