package com.lmlasmo.gioscito.schema.property.defaultoption.impl;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionValidator;
import com.lmlasmo.gioscito.schema.type.DateTimeType;
import com.lmlasmo.gioscito.schema.type.DateType;
import com.lmlasmo.gioscito.schema.type.TimeType;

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
