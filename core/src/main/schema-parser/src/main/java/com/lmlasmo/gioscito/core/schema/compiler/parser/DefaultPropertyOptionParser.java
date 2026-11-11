package com.lmlasmo.gioscito.core.schema.compiler.parser;

public interface DefaultPropertyOptionParser {

	boolean matcher(String key);
	
	DefaultPropertyOptionParserResult parse(Object option);
	
}
