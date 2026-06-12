package com.lmlasmo.gioscito.scheme.property.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.scheme.property.DistinctProperty;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

public class DistinctPropertyParser implements FieldPropertyParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("distinct");
	}

	@Override
	public FieldPropertyParserResult<? extends FieldProperty> parse(Object value) {
		boolean active = true;
		
		if(value != null) {
			if(value instanceof Boolean bool) {
				active = bool;
			}else {
				return ResultErrorHelper.mountPropertyError("Distint", "Expected a boolean value. Default: true");
			}
		}
		
		return new FieldPropertyParserResult<>(new DistinctProperty(active));
	}

	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of(ArrayType.class);
	}

}
