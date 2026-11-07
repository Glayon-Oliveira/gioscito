package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import com.lmlasmo.gioscito.core.flow.content.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.schema.FieldProperty;
import com.lmlasmo.gioscito.core.schema.FieldSchema;

public interface PropertyContentTransformerFactory extends FieldContentFactory<FieldPropertyContentTransformer>,
	NestedContentSupport {

	public boolean supports(FieldProperty property);
	
	@Override
	public default boolean supports(FieldSchema fieldSchema) {
		return fieldSchema.getProperties()
				.stream()
				.anyMatch(this::supports);
	}
	
}
