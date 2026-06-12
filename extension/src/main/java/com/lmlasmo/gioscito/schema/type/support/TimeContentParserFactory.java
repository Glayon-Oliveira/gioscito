package com.lmlasmo.gioscito.schema.type.support;

import java.time.LocalTime;
import java.time.OffsetTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.Temporal;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.type.TimeType;

public class TimeContentParserFactory implements FieldContentParserFactory {

	@Override
	public FieldContentParser create(FieldSchema fieldSchema) {
		String fieldName = fieldSchema.getName();
		
		return value -> {
			if(value == null) return ParserResult.ok(value);
			
			String strValue = value.toString();
			
			try {
				Temporal time = (strValue.matches(".*(?:Z|[+-]\\d{1,2}:\\d{2})$"))
						? OffsetTime.parse(strValue).toLocalTime()
						: LocalTime.parse(strValue);
				
				return ParserResult.ok(time);
			}catch(DateTimeParseException e) {
				return ParserResult.fail(new ParserError(
						fieldName,
						"Expected time in ISO format (HH:mm[:ss]) with or without offset. Example: 14:30:00, 14:30+01:00"
						));
			}
		};
	}

	@Override
	public boolean supports(FieldType type) {
		return type instanceof TimeType;
	}

}
