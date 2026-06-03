package com.lmlasmo.gioscito.scheme.type;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DateTypeSupport {
	
	public static class TypeParser implements FieldTypeParser {

		@Override
		public boolean matcher(String key) {
			return key.equals("date");
		}

		@Override
		public FieldTypeParserResult<? extends FieldType> parse(Object value) {
			return new FieldTypeParserResult<>(new DateType());
		}

	}
	
	
	
	public static class ParserFactory implements FieldContentParserFactory {

		@Override
		public FieldContentParser create(FieldScheme fieldScheme) {
			String fieldName = fieldScheme.getName();
			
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

}
