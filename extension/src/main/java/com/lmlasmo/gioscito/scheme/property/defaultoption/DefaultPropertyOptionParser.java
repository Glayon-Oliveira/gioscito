package com.lmlasmo.gioscito.scheme.property.defaultoption;

public interface DefaultPropertyOptionParser {

	boolean matcher(Object option);
	
	DefaultPropertyOption parse(Object option);
	
}
