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
public final class BooleanTypeSupport {
	
	public static class TypeParser implements FieldTypeParser {

		@Override
		public boolean matcher(String key) {
			return key.equals("boolean") || key.equals("bool");
		}

		@Override
		public FieldTypeParserResult<? extends FieldType> parse(Object value) { 
			return new FieldTypeParserResult<>(new BooleanType());
		}

	}
	
	
	
	public static class ParserFactory implements FieldContentParserFactory {

		@Override
		public FieldContentParser create(FieldScheme fieldScheme) {
			String fieldName = fieldScheme.getName();
			
			return value -> {
				if(value == null) return ParserResult.ok(value);
				
				if(value instanceof Boolean) return ParserResult.ok(value);
				
				return switch (value.toString().trim().toLowerCase()) {
						case "true" -> ParserResult.ok(true);
						case "false" -> ParserResult.ok(false);
						default -> ParserResult.fail(new ParserError(fieldName, "Expected 'true' or 'false'"));
					};
			};
		}

		@Override
		public boolean supports(FieldType type) {
			return type instanceof BooleanType;
		}

	}

}