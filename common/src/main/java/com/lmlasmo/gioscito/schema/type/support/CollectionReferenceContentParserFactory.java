package com.lmlasmo.gioscito.schema.type.support;

import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.ParserError;
import com.lmlasmo.gioscito.core.flow.content.ParserResult;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class CollectionReferenceContentParserFactory implements FieldContentParserFactory {

	private FieldContentParserFactory fieldParserFactory;
	
	@Override
	public FieldContentParser create(FieldSchema fieldSchema) {
		String name = fieldSchema.getName();
		
		if(fieldParserFactory != null) {
			return fieldParserFactory.create(fieldSchema);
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