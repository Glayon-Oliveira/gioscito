package com.lmlasmo.gioscito.scheme.type;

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
public final class StringTypeSupport {
	
	public static class TypeParser implements FieldTypeParser {

		@Override
		public boolean matcher(String key) {
			return key.equals("string");
		}

		@Override
		public FieldTypeParserResult<? extends FieldType> parse(Object value) {
			return new FieldTypeParserResult<>(new StringType());
		}

	}
	
	
	
	public static class ParserFactory implements FieldContentParserFactory {
		
		@Override
		public FieldContentParser create(FieldScheme fieldScheme) {
			String name = fieldScheme.getName();
			
			return value -> {
				if(value == null) return ParserResult.ok(value);
				
				if(canParse(value)) {
					return ParserResult.ok(value.toString());
				}else {
					return ParserResult.fail(new ParserError(name, "Must be string"));
				}
			};
		}

		@Override
		public boolean supports(FieldType type) {
			return type instanceof StringType;
		}
		
		private boolean canParse(Object value) {
			return value instanceof String ||
					value instanceof Character ||
					value instanceof Number ||
					value instanceof Boolean;
		}
		
	}

}