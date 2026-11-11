package com.lmlasmo.gioscito.schema.property.defaultoption.impl;

import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyOptionParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyOptionParserResult;

public class RandomIntegerOptionParser implements DefaultPropertyOptionParser {
	
	public static final String NAME = "random_integer";
	
	@Override
	public boolean matcher(String name) {
		return name.equals(NAME);
	}

	@Override
	public DefaultPropertyOptionParserResult parse(Object option) {
		return new DefaultPropertyOptionParserResult(new RandomIntegerOption());
	}

}
