package com.lmlasmo.gioscito.scheme.type.support;

import java.util.UUID;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.type.UUIDType;

public class UUIDContentParserFactory implements FieldContentParserFactory {

	@Override
	public FieldContentParser create(FieldScheme fieldScheme) {
		String fieldName = fieldScheme.getName();
		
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
