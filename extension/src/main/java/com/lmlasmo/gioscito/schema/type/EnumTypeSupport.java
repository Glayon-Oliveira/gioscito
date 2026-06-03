package com.lmlasmo.gioscito.schema.type;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EnumTypeSupport {
	
	public static class TypeParser implements FieldTypeParser {
		
		@Override
		public boolean matcher(String key) {
			return key.startsWith("enum:");
		}

		@Override
		public FieldTypeParserResult<? extends FieldType> parse(Object value) {
			String[] enumValues = value.toString().replaceFirst("enum:", "")
					.split(";");
			
			if(enumValues.length == 0 || (enumValues.length == 1 && enumValues[0].isBlank())) {
				return mountError("The enum must have one or more values");
			}
			
			for(int cc = 0; cc < enumValues.length; cc++) {
				String enumValue = enumValues[cc].trim();
				
				if(enumValue.startsWith("\"") && enumValue.endsWith("\"")) {
					enumValue = enumValue.substring(1, enumValue.length()-1);
				}
				
				if(enumValue.isBlank()) {
					return mountError("The values cannot be blank");
				}
				
				if(!enumValue.matches("^[A-Za-z_][A-Za-z0-9_]*$")) {
					return mountError("The values must have only letters, digits or underscores, and must start with a letter or underscore");
				}
				
				enumValues[cc] = enumValue;
			}
			
			if(Set.of(enumValues).size() != enumValues.length) {
				return mountError("Enum contains duplicated values");
			}
			
			return new FieldTypeParserResult<>(new EnumType(enumValues));
		}
		
		private FieldTypeParserResult<? extends FieldType> mountError(String message) {
			return ResultErrorHelper.mountTypeError("Enum", message);
		}

	}
	
	
	public static class ParserFactory implements FieldContentParserFactory {

		@Override
		public FieldContentParser create(FieldSchema fieldSchema) {
			String fieldName = fieldSchema.getName();
			
			Set<String> enumValues = ((EnumType) fieldSchema.getType()).getValues();
			
			return value -> {
				if(value == null) return ParserResult.ok(value);
				
				String strValue = value.toString().trim();
				
				if(enumValues.contains(strValue)) {
					return ParserResult.ok(strValue);
				}else {
					return ParserResult.fail(new ParserError(fieldName, "Expected a value from: " + enumValues));
				}
			};
		}

		@Override
		public boolean supports(FieldType type) {
			return type instanceof EnumType;
		}

	}

}
