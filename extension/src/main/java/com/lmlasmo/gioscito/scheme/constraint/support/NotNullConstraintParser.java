package com.lmlasmo.gioscito.scheme.constraint.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.constraint.NotNullConstraint;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

public class NotNullConstraintParser implements FieldConstraintParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("not_null");
	}

	@Override
	public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
		boolean active = true;
		
		if(value != null) {
			if(value instanceof Boolean bool) {
				active = bool;
			}else {
				return ResultErrorHelper.mountConstraintError("Not Null", "Expected a boolean value or null. Default: true)");
			}
		}
		
		return new FieldConstraintParserResult<>(new NotNullConstraint(active));
	}

	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of();
	}

}
