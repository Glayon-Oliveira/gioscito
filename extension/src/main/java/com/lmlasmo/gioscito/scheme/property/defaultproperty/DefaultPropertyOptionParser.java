package com.lmlasmo.gioscito.scheme.property.defaultproperty;

public interface DefaultPropertyOptionParser {

	boolean matcher(Object option);
	
	DefaultPropertyOption parse(Object option);
	
}
