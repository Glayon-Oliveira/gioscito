package com.lmlasmo.gioscito.schema.property.defaultoption.impl;

import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionParser;

public class NowOptionParser implements DefaultPropertyOptionParser {
	
	public static final String NAME = "now";
	
	@Override
	public boolean matcher(Object option) {
		return option.equals(NAME);
	}

	@Override
	public DefaultPropertyOption parse(Object option) {
		return new NowOption();
	}

}
