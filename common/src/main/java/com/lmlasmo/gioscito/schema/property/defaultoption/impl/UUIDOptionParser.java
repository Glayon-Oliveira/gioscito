package com.lmlasmo.gioscito.schema.property.defaultoption.impl;

import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyOptionParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyOptionParserResult;

public class UUIDOptionParser implements DefaultPropertyOptionParser {
	
	public static final String NAME = "uuid";
	
	@Override
	public boolean matcher(String name) {
		return name.equals(NAME);
	}

	@Override
	public DefaultPropertyOptionParserResult parse(Object option) {
		return new DefaultPropertyOptionParserResult(new UUIDOption());
	}

}
