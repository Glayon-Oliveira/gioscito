package com.lmlasmo.gioscito.schema.util;

import java.util.Optional;

import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldProperty;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;

public interface ExtractHelper {
	
	public static <T extends FieldConstraint> Optional<T> extractConstraint(FieldSchema field, Class<T> type) {
		return field.getConstraints()
				.stream()
				.filter(type::isInstance)
				.map(type::cast)
				.findFirst();
	}

	public static <T extends FieldProperty> Optional<T> extractProperty(FieldSchema field, Class<T> type) {
		return field.getProperties()
				.stream()
				.filter(type::isInstance)
				.map(type::cast)
				.findFirst();
	}
	
	
	
}
