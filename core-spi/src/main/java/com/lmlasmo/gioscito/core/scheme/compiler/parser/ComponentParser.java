package com.lmlasmo.gioscito.core.scheme.compiler.parser;

interface ComponentParser<T extends ComponentParserResult<?>> {
	
	public boolean matcher(String key);
	
	public T parse(Object value);
	
}
