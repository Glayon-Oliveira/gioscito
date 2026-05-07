package com.lmlasmo.gioscito.core.schema.compiler.parser;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldType;

public interface FieldConstraintParser extends ComponentParser<FieldConstraintParserResult<? extends FieldConstraint>> {
		
	public default boolean supports(FieldType type) {
		Set<Class<? extends FieldType>> supported = supportedTypes();
		
		boolean isRejected = rejectedTypes().stream()
				.anyMatch(ft -> ft.isInstance(type));
		
		boolean isSupported = (supported.isEmpty())
				? true
				: supported.stream()
					.anyMatch(ft -> ft.isInstance(type));
		
		return isSupported && !isRejected;
	}
	
	public Set<Class<? extends FieldType>> supportedTypes();
	
	public default Set<Class<? extends FieldType>> rejectedTypes() {
		return Set.of();
	}
	
}
