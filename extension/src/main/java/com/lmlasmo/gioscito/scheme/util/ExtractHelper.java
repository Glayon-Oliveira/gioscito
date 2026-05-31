package com.lmlasmo.gioscito.scheme.util;

import java.util.Optional;

import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

public interface ExtractHelper {
	
	public static <T extends FieldConstraint> Optional<T> extractConstraint(FieldScheme field, Class<T> type) {
		return field.getConstraints()
				.stream()
				.filter(type::isInstance)
				.map(type::cast)
				.findFirst();
	}

	public static <T extends FieldProperty> Optional<T> extractProperty(FieldScheme field, Class<T> type) {
		return field.getProperties()
				.stream()
				.filter(type::isInstance)
				.map(type::cast)
				.findFirst();
	}
	
	
	
}
