package com.lmlasmo.gioscito.schema.type.support;

import java.time.DateTimeException;
import java.time.ZoneId;

import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.ParserError;
import com.lmlasmo.gioscito.core.flow.content.ParserResult;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.schema.type.TimeZoneType;

public class TimeZoneContentParserFactory implements FieldContentParserFactory {

	@Override
	public FieldContentParser create(FieldSchema fieldSchema) {
		String name = fieldSchema.getName();
		
		return value -> {
			if(value == null) return ParserResult.ok(value);
			
			try {
				return ParserResult.ok(ZoneId.of(value.toString()));
			}catch(DateTimeException e) {
				return ParserResult.fail(new ParserError(
						name,
						"Invalid time zone. Examples: UTC, Europe/London, America/Sao_Paulo"
						));
			}
			
		};
	}

	@Override
	public boolean supports(FieldType type) {
		return type instanceof TimeZoneType;
	}

}
