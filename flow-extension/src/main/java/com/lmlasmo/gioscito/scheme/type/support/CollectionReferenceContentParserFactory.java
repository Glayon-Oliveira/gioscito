package com.lmlasmo.gioscito.scheme.type.support;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.type.CollectionReferenceType;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class CollectionReferenceContentParserFactory implements FieldContentParserFactory {

	private FieldContentParserFactory fieldParserFactory;
	
	@Override
	public FieldContentParser create(FieldScheme fieldScheme) {
		String name = fieldScheme.getName();
		
		if(fieldParserFactory != null) {
			return fieldParserFactory.create(fieldScheme);
		}
		
		return value -> {
			if(value == null) return ParserResult.ok(value);
			
			if(value instanceof String str) {
				return ParserResult.ok(str);
			}
			
			return ParserResult.fail(new ParserError(name, "It was expected a string"));
		};
	}

	@Override
	public boolean supports(FieldType type) {
		return type instanceof CollectionReferenceType;
	}
	
}