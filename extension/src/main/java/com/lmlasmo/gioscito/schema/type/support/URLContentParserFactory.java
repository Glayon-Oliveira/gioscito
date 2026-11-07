package com.lmlasmo.gioscito.schema.type.support;

import java.net.URI;
import java.net.URL;

import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.ParserError;
import com.lmlasmo.gioscito.core.flow.content.ParserResult;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.schema.type.URLType;

public class URLContentParserFactory implements FieldContentParserFactory {

	@Override
	public FieldContentParser create(FieldSchema fieldSchema) {
		String fieldName = fieldSchema.getName();
		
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
