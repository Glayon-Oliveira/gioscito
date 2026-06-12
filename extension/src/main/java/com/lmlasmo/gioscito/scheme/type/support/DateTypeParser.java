package com.lmlasmo.gioscito.scheme.type.support;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.type.DateType;

public class DateTypeParser implements FieldTypeParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("date");
	}

	@Override
	public FieldTypeParserResult<? extends FieldType> parse(Object value) {
		return new FieldTypeParserResult<>(new DateType());
	}

}
