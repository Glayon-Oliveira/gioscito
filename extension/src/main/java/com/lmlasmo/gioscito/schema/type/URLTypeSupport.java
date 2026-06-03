package com.lmlasmo.gioscito.schema.type;

import java.net.URI;
import java.net.URL;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class URLTypeSupport {
	
	public static class TypeParser implements FieldTypeParser {

		@Override
		public boolean matcher(String key) {
			return key.equals("url");
		}

		@Override
		public FieldTypeParserResult<? extends FieldType> parse(Object value) {
			return new FieldTypeParserResult<>(new URLType());
		}

	}
	
	
	
	public static class ParserFactory implements FieldContentParserFactory {

		@Override
		public FieldContentParser create(FieldSchema fieldSchema) {
			String fieldName = fieldSchema.getName();
			
			return value -> {
				if(value == null) return ParserResult.ok(value);
				
				try {
					URL url = URI.create(value.toString()).toURL();
					return ParserResult.ok(url);
				} catch (Exception e) {
					return ParserResult.fail(new ParserError(fieldName, "The value is a malformed url"));
				}
			};
		}

		@Override
		public boolean supports(FieldType type) {
			return type instanceof URLType;
		}

	}

}
