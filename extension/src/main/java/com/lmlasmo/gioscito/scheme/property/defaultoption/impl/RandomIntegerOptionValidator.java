package com.lmlasmo.gioscito.scheme.property.defaultoption.impl;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOptionValidator;
import com.lmlasmo.gioscito.scheme.type.IntegerType;

public class RandomIntegerOptionValidator implements DefaultPropertyOptionValidator {
	
	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of(IntegerType.class);
	}
	
	@Override
	public Class<? extends DefaultPropertyOption> optionType() {
		return RandomIntegerOption.class;
	}

}
