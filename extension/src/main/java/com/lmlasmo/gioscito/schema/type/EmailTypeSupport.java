package com.lmlasmo.gioscito.schema.type;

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
public final class EmailTypeSupport {
	
	public static class TypeParser implements FieldTypeParser {

		@Override
		public boolean matcher(String key) {
			return key.equals("email");
		}

		@Override
		public FieldTypeParserResult<? extends FieldType> parse(Object value) {
			return new FieldTypeParserResult<>(new EmailType());
		}

	}
	
	
	
	public static class ParserFactory implements FieldContentParserFactory {
		
		private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@([A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$";

		@Override
		public FieldContentParser create(FieldSchema fieldSchema) {
			String fieldName = fieldSchema.getName();
			
			return value -> {
				if(value == null) return ParserResult.ok(value);
				
				if(value.toString().matches(EMAIL_REGEX)) {
					return ParserResult.ok(value);
				}else {
					return ParserResult.fail(new ParserError(fieldName, "The value is a malformed email"));
				}
			};
		}

		@Override
		public boolean supports(FieldType type) {
			return type instanceof EmailType;
		}

	}

}
