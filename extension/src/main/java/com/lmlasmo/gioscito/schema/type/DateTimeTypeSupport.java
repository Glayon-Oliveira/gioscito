package com.lmlasmo.gioscito.schema.type;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.Temporal;
import java.util.Arrays;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.type.DateTimeType.DateTimeMode;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DateTimeTypeSupport {
	
	public static class TypeParser implements FieldTypeParser {

		@Override
		public boolean matcher(String key) {
			return key.equals("datetime") || key.equals("date_time") ||
					key.startsWith("datetime:") || key.startsWith("date_time:");
		}

		@Override
		public FieldTypeParserResult<? extends FieldType> parse(Object value) {
			String strValue = value.toString()
					.replaceFirst("date_time", "datetime")
					.trim();
			
			if(strValue.startsWith("datetime:")) {
				String option = strValue.replaceFirst("datetime:", "");
				
				if(option.isBlank()) {
					return ResultErrorHelper.mountTypeError("Datetime", "Option cannot be blank. Expected a option from: " + Arrays.toString(DateTimeMode.values()));
				}
				
				try {
					DateTimeMode mode = DateTimeMode.valueOf(option.toUpperCase());
					
					return new FieldTypeParserResult<>(new DateTimeType(mode));
				}catch(Exception e) {
					return ResultErrorHelper.mountTypeError("Datetime", "Expected a option from: " + Arrays.toString(DateTimeMode.values()));
				}
			}
			
			return new FieldTypeParserResult<>(new DateTimeType());
		}

	}
	
	
	
	public static class ParserFactory implements FieldContentParserFactory {

		@Override
		public FieldContentParser create(FieldSchema fieldSchema) {
			String fieldName = fieldSchema.getName();
			DateTimeMode mode = ((DateTimeType) fieldSchema.getType()).getMode();
			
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

}
