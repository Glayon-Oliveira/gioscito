package com.lmlasmo.gioscito.schema.property.defaultoption.impl;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionValidator;
import com.lmlasmo.gioscito.schema.type.StringType;
import com.lmlasmo.gioscito.schema.type.UUIDType;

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
