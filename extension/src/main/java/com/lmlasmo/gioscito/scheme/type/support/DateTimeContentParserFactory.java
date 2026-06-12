package com.lmlasmo.gioscito.scheme.type.support;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.Temporal;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.type.DateTimeType;
import com.lmlasmo.gioscito.scheme.type.DateTimeType.DateTimeMode;

public class DateTimeContentParserFactory implements FieldContentParserFactory {

	@Override
	public FieldContentParser create(FieldScheme fieldScheme) {
		String fieldName = fieldScheme.getName();
		DateTimeMode mode = ((DateTimeType) fieldScheme.getType()).getMode();
		
		return value -> {
			if(value == null) return ParserResult.ok(value);
			
			String strValue = value.toString();
			
			try {
				Temporal datetime = switch (mode) {
					case LOCAL: {
						if(strValue.matches(".*(?:Z|[+-]\\d{1,2}:\\d{2})$")) {
							yield OffsetDateTime.parse(strValue).toLocalDateTime();
						}else {
							yield LocalDateTime.parse(strValue);
						}
					}
					case OFFSET: {
						yield OffsetDateTime.parse(strValue);
					}
					case TIMESTAMP: {
						yield Instant.parse(strValue);
					}
				};
					
				
				return ParserResult.ok(datetime);
			}catch(DateTimeParseException e) {
				String messageTemplate = "Expected a datetime in ISO format (yyyy-MM-dd'T'HH:mm:ss) %s. Example: %s. Reject: " + value;
				
				String message = switch (mode) {
					case LOCAL: {
						yield messageTemplate.formatted("with or without offset", "1987-07-24T14:30:00+01:00");
					}
					case OFFSET:
					case TIMESTAMP: {
						yield messageTemplate.formatted("with offset", "1987-07-24T14:30:00+01:00");
					}
				};
				
				return ParserResult.fail(new ParserError(fieldName, message));
			}
		};
	}

	@Override
	public boolean supports(FieldType type) {
		return type instanceof DateTimeType;
	}

}
