package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.schema.model.FieldProperty;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;

public interface PropertyContentValidatorFactory extends FieldContentFactory<FieldPropertyContentValidator>,
	NestedContentSupport {
	
	public boolean supports(FieldProperty property);
	
	@Override
	public default boolean supports(FieldSchema fieldSchema) {
		return fieldSchema.getProperties()
				.stream()
				.anyMatch(this::supports);
	}
	
}
