package com.lmlasmo.gioscito.schema.property.defaultoption.impl;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionValidator;
import com.lmlasmo.gioscito.schema.type.IntegerType;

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
