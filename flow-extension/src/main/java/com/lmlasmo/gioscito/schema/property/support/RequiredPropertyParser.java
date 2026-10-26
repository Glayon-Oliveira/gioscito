package com.lmlasmo.gioscito.schema.property.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldPropertyParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldPropertyParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldProperty;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.property.RequiredProperty;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

public class RequiredPropertyParser implements FieldPropertyParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("required");
	}

	@Override
	public FieldPropertyParserResult<? extends FieldProperty> parse(Object value) {
		if(value != null) {
			return ResultErrorHelper.mountPropertyError("Required", "It not accept value");
		}
		
		return new FieldPropertyParserResult<>(new RequiredProperty());
	}

	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of();
	}
		
}
