package com.lmlasmo.gioscito.scheme.type.support;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.type.BooleanType;

public class BooleanContentParserFactory implements FieldContentParserFactory {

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
