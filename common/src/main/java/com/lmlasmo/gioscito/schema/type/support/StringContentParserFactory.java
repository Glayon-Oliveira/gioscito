package com.lmlasmo.gioscito.schema.type.support;

import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.ParserError;
import com.lmlasmo.gioscito.core.flow.content.ParserResult;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.schema.type.StringType;

public class StringContentParserFactory implements FieldContentParserFactory {
	
	@Override
	public FieldContentParser create(FieldSchema fieldSchema) {
		String name = fieldSchema.getName();
		
		return value -> {
			if(value == null) return ParserResult.ok(value);
			
			if(canParse(value)) {
				return ParserResult.ok(value.toString());
			}else {
				return ParserResult.fail(new ParserError(name, "Must be string"));
			}
		};
	}

	@Override
	public boolean supports(FieldType type) {
		return type instanceof StringType;
	}
	
	private boolean canParse(Object value) {
		return value instanceof String ||
				value instanceof Character ||
				value instanceof Number ||
				value instanceof Boolean;
	}

}
