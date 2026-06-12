package com.lmlasmo.gioscito.scheme.type.support;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.type.TimeZoneType;

public class TimeZoneTypeParser implements FieldTypeParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("time_zone");
	}

	@Override
	public FieldTypeParserResult<? extends FieldType> parse(Object value) {
		return new FieldTypeParserResult<>(new TimeZoneType());
	}

}
