package com.lmlasmo.gioscito.scheme.type.support;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.type.EmailType;

public class EmailContentParserFactory implements FieldContentParserFactory {
	
	private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@([A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$";

	@Override
	public FieldContentParser create(FieldScheme fieldScheme) {
		String fieldName = fieldScheme.getName();
		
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
