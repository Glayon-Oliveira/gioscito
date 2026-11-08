package com.lmlasmo.gioscito.schema.type.support;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.ParserError;
import com.lmlasmo.gioscito.core.flow.content.ParserResult;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.schema.type.DateType;

public class DateContentParserFactory implements FieldContentParserFactory {

	@Override
	public FieldContentParser create(FieldSchema fieldSchema) {
		String fieldName = fieldSchema.getName();
		
		return value -> {
			if(value == null) return ParserResult.ok(value);
			
			try {
				LocalDate date = LocalDate.parse(value.toString());
				return ParserResult.ok(date);
			} catch (DateTimeParseException e) {
				return ParserResult.fail(new ParserError(fieldName, "Expected date in ISO format (yyyy-MM-dd). Example: 1987-07-24"));
			}
		};
	}

	@Override
	public boolean supports(FieldType type) {
		return type instanceof DateType;
	}

}
