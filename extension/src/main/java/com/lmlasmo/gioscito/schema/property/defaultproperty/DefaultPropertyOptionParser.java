package com.lmlasmo.gioscito.schema.property.defaultproperty;

public interface DefaultPropertyOptionParser {

	boolean matcher(Object option);
	
	DefaultPropertyOption parse(Object option);
	
}
