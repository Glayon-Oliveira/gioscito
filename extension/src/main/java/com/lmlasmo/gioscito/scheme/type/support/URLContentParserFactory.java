package com.lmlasmo.gioscito.scheme.type.support;

import java.net.URI;
import java.net.URL;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.type.URLType;

public class URLContentParserFactory implements FieldContentParserFactory {

	@Override
	public FieldContentParser create(FieldScheme fieldScheme) {
		String fieldName = fieldScheme.getName();
		
		return value -> {
			if(value == null) return ParserResult.ok(value);
			
			try {
				URL url = URI.create(value.toString()).toURL();
				return ParserResult.ok(url);
			} catch (Exception e) {
				return ParserResult.fail(new ParserError(fieldName, "The value is a malformed url"));
			}
		};
	}

	@Override
	public boolean supports(FieldType type) {
		return type instanceof URLType;
	}

}
