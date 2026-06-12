package com.lmlasmo.gioscito.schema.type.support;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.type.BooleanType;

public class BooleanTypeParser implements FieldTypeParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("boolean") || key.equals("bool");
	}

	@Override
	public FieldTypeParserResult<? extends FieldType> parse(Object value) { 
		return new FieldTypeParserResult<>(new BooleanType());
	}

}
