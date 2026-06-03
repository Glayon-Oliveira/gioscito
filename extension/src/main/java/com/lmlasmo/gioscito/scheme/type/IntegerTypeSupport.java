package com.lmlasmo.gioscito.scheme.type;

import java.util.Set;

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
public final class IntegerTypeSupport {
	
	public static class TypeParser implements FieldTypeParser {

		@Override
		public boolean matcher(String key) {
			return key.equals("integer");
		}

		@Override
		public FieldTypeParserResult<? extends FieldType> parse(Object value) {
			return new FieldTypeParserResult<>(new IntegerType());
		}

	}
	
	
	
	public static class ParserFactory implements FieldContentParserFactory {

		@Override
		public FieldContentParser create(FieldScheme fieldScheme) {
			String name = fieldScheme.getName();
			
			Set<Class<? extends Number>> allowed = Set.of(
					Byte.class,
					Short.class,
					Integer.class,
					Long.class
					);
			
			return value -> {
				if(value == null) return ParserResult.ok(value);
				
				if(value instanceof Number numberValue) {
					if(!allowed.contains(numberValue.getClass())) {
						return ParserResult.fail(new ParserError(name, "Only 64-bit integers are supported"));
					}
					
					return ParserResult.ok(numberValue.longValue());
				}else {
					try {
						return ParserResult.ok(Long.parseLong(value.toString().trim()));
					} catch (Exception e) {
						return ParserResult.fail(new ParserError(name, "Must be integer number"));
					}
				}
			};
		}

		@Override
		public boolean supports(FieldType type) {
			return type instanceof IntegerType;
		}

	}

}
