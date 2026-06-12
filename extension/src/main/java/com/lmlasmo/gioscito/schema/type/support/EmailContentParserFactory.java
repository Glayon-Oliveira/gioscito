package com.lmlasmo.gioscito.schema.type.support;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.type.EmailType;

public class EmailContentParserFactory implements FieldContentParserFactory {
	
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
