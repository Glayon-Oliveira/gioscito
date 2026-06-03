package com.lmlasmo.gioscito.scheme.type;

import java.time.DateTimeException;
import java.time.ZoneId;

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
public final class TimeZoneTypeSupport {

	public static class TypeParser implements FieldTypeParser {

		@Override
		public boolean matcher(String key) {
			return key.equals("time_zone");
		}

		@Override
		public FieldTypeParserResult<? extends FieldType> parse(Object value) {
			return new FieldTypeParserResult<>(new TimeZoneType());
		}
		
	}
	
	
	
	public static class ContentParser implements FieldContentParserFactory {

		@Override
		public FieldContentParser create(FieldScheme fieldScheme) {
			String name = fieldScheme.getName();
			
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
	
	
}
