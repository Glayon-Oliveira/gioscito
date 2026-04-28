package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;

public interface FieldContentParserFactory extends FieldContentFactory<FieldContentParser> {

	public boolean supports(FieldType type);
	
	@Override
	public default boolean supports(FieldSchema fieldSchema) {
		return supports(fieldSchema.getType());
	}
	
}
