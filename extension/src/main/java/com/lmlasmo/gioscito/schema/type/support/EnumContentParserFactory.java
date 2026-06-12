package com.lmlasmo.gioscito.schema.type.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.type.EnumType;

public class EnumContentParserFactory implements FieldContentParserFactory {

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
