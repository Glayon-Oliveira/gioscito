package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;

public interface FieldContentParserFactory extends FieldContentFactory<FieldContentParser> {

	public boolean supports(FieldType type);
	
	@Override
	public default boolean supports(FieldSchema fieldSchema) {
		return supports(fieldSchema.getType());
	}
	
}
