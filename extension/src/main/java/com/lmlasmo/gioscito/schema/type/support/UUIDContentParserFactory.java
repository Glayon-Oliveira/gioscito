package com.lmlasmo.gioscito.schema.type.support;

import java.util.UUID;

import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.ParserError;
import com.lmlasmo.gioscito.core.flow.content.ParserResult;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.schema.type.UUIDType;

public class UUIDContentParserFactory implements FieldContentParserFactory {

	@Override
	public FieldContentParser create(FieldSchema fieldSchema) {
		String fieldName = fieldSchema.getName();
		
		return value -> {
			if(value == null) return ParserResult.ok(value);
			
			try {
				UUID uuid = UUID.fromString(value.toString());
				return ParserResult.ok(uuid);
			} catch (IllegalArgumentException e) {
				return ParserResult.fail(new ParserError(
						fieldName,
						"Expected a UUID in format xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
						));
			}
		};
	}

	@Override
	public boolean supports(FieldType type) {
		return type instanceof UUIDType;
	}

}
