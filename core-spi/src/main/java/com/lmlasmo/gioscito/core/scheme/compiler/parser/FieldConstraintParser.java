package com.lmlasmo.gioscito.core.scheme.compiler.parser;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;

public interface FieldConstraintParser extends ComponentParser<FieldConstraintParserResult<? extends FieldConstraint>> {
		
	public default boolean supports(FieldType type) {
		Set<Class<? extends FieldType>> supported = supportedTypes();
		
		if(supported.isEmpty()) return true;
		
		return supported.stream()
				.anyMatch(type.getClass()::isInstance);
	}
	
	public abstract Set<Class<? extends FieldType>> supportedTypes();
	
}
