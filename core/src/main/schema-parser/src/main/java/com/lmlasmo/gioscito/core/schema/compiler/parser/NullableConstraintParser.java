package com.lmlasmo.gioscito.core.schema.compiler.parser;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.core.schema.NullableConstraint;

public class NullableConstraintParser implements FieldConstraintParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("nullable");
	}

	@Override
	public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
		boolean nullable = true;
		
		if(value != null) {
			if(value instanceof Boolean bool) {
				nullable = bool;
			}else {
				return new FieldConstraintParserResult<>(new ComponentParserError(
						"Nullable", "Expected a boolean value or null. Default: true)"
						));
			}
		}
		
		return new FieldConstraintParserResult<>(new NullableConstraint(nullable));
	}

	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of();
	}
	
}
