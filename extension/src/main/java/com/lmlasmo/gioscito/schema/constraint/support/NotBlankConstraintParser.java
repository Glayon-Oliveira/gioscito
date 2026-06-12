package com.lmlasmo.gioscito.schema.constraint.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.constraint.NotBlankConstraint;
import com.lmlasmo.gioscito.schema.type.StringType;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

public class NotBlankConstraintParser implements FieldConstraintParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("not_blank");
	}

	@Override
	public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
		boolean active = true;
		
		if(value != null) {
			if(value instanceof Boolean bool) {
				active = bool;
			}else {
				return ResultErrorHelper.mountConstraintError("Not Blank", "Expected a boolean value or null. Default: true)");
			}
		}
		
		return new FieldConstraintParserResult<>(new NotBlankConstraint(active));
	}

	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of(StringType.class);
	}

}
