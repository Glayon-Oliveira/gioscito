package com.lmlasmo.gioscito.scheme.property.defaultoption.impl;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOptionValidator;
import com.lmlasmo.gioscito.scheme.type.StringType;
import com.lmlasmo.gioscito.scheme.type.UUIDType;

public class UUIDOptionValidator implements DefaultPropertyOptionValidator {
	
	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of(StringType.class, UUIDType.class);
	}

	@Override
	public Class<? extends DefaultPropertyOption> optionType() {
		return UUIDOption.class;
	}

}
