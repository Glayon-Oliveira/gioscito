package com.lmlasmo.gioscito.schema.type.support;

import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.ParserError;
import com.lmlasmo.gioscito.core.flow.content.ParserResult;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.schema.type.BooleanType;

public class BooleanContentParserFactory implements FieldContentParserFactory {

	@Override
	public FieldContentParser create(FieldSchema fieldSchema) {
		String fieldName = fieldSchema.getName();
		
		return value -> {
			if(value == null) return ParserResult.ok(value);
			
			if(value instanceof Boolean) return ParserResult.ok(value);
			
			return switch (value.toString().trim().toLowerCase()) {
					case "true" -> ParserResult.ok(true);
					case "false" -> ParserResult.ok(false);
					default -> ParserResult.fail(new ParserError(fieldName, "Expected 'true' or 'false'"));
				};
		};
	}

	@Override
	public boolean supports(FieldType type) {
		return type instanceof BooleanType;
	}

}
