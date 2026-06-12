package com.lmlasmo.gioscito.scheme.property.defaultoption.impl;

import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOptionParser;

public class RandomIntegerOptionParser implements DefaultPropertyOptionParser {
	
	public static final String NAME = "random_integer";
	
	@Override
	public boolean matcher(Object option) {
		return option.equals(NAME);
	}

	@Override
	public DefaultPropertyOption parse(Object option) {
		return new RandomIntegerOption();
	}

}
