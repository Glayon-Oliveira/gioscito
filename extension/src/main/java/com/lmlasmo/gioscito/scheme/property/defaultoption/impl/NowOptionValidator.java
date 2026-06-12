package com.lmlasmo.gioscito.scheme.property.defaultoption.impl;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOptionValidator;
import com.lmlasmo.gioscito.scheme.type.DateTimeType;
import com.lmlasmo.gioscito.scheme.type.DateType;
import com.lmlasmo.gioscito.scheme.type.TimeType;

public class NowOptionValidator implements DefaultPropertyOptionValidator {
	
	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of(
				DateType.class,
				TimeType.class,
				DateTimeType.class
				);
	}
	
	@Override
	public Class<? extends DefaultPropertyOption> optionType() {
		return NowOption.class;
	}

}
