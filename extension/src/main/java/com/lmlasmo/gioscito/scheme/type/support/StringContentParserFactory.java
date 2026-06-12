package com.lmlasmo.gioscito.scheme.type.support;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.type.StringType;

public class StringContentParserFactory implements FieldContentParserFactory {
	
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
