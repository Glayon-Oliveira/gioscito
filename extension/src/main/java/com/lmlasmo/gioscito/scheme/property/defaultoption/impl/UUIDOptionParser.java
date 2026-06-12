package com.lmlasmo.gioscito.scheme.property.defaultoption.impl;

import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOptionParser;

public class UUIDOptionParser implements DefaultPropertyOptionParser {
	
	public static final String NAME = "uuid";
	
	@Override
	public boolean matcher(Object option) {
		return option.equals(NAME);
	}

	@Override
	public DefaultPropertyOption parse(Object option) {
		return new UUIDOption();
	}

}
