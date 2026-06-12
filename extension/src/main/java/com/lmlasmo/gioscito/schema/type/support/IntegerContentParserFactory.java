package com.lmlasmo.gioscito.schema.type.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.type.IntegerType;

public class IntegerContentParserFactory implements FieldContentParserFactory {

	@Override
	public FieldContentParser create(FieldSchema fieldSchema) {
		String name = fieldSchema.getName();
		
		Set<Class<? extends Number>> allowed = Set.of(
				Byte.class,
				Short.class,
				Integer.class,
				Long.class
				);
		
		return value -> {
			if(value == null) return ParserResult.ok(value);
			
			if(value instanceof Number numberValue) {
				if(!allowed.contains(numberValue.getClass())) {
					return ParserResult.fail(new ParserError(name, "Only 64-bit integers are supported"));
				}
				
				return ParserResult.ok(numberValue.longValue());
			}else {
				try {
					return ParserResult.ok(Long.parseLong(value.toString().trim()));
				} catch (Exception e) {
					return ParserResult.fail(new ParserError(name, "Must be integer number"));
				}
			}
		};
	}

	@Override
	public boolean supports(FieldType type) {
		return type instanceof IntegerType;
	}

}
