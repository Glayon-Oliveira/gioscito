package com.lmlasmo.gioscito.schema.property.defaultoption;

public interface DefaultPropertyOptionParser {

	boolean matcher(Object option);
	
	DefaultPropertyOption parse(Object option);
	
}
