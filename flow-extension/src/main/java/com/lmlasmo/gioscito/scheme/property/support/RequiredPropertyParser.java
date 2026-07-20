package com.lmlasmo.gioscito.scheme.property.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.property.RequiredProperty;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

public class RequiredPropertyParser implements FieldPropertyParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("required");
	}

	@Override
	public FieldPropertyParserResult<? extends FieldProperty> parse(Object value) {
		if(value != null) {
			return ResultErrorHelper.mountPropertyError("NotNull", "It not accept value");
		}
		
		return new FieldPropertyParserResult<>(new RequiredProperty());
	}

	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of();
	}
		
}