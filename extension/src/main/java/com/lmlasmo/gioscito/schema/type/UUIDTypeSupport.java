package com.lmlasmo.gioscito.schema.type;

import java.util.UUID;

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
public final class UUIDTypeSupport {
	
	public static class TypeParser implements FieldTypeParser {

		@Override
		public boolean matcher(String key) {
			return key.equals("uuid");
		}

		@Override
		public FieldTypeParserResult<? extends FieldType> parse(Object value) {
			return new FieldTypeParserResult<>(new UUIDType());
		}

	}
	
	
	
	public static class ParserFactory implements FieldContentParserFactory {

		@Override
		public FieldContentParser create(FieldSchema fieldSchema) {
			String fieldName = fieldSchema.getName();
			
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

}
