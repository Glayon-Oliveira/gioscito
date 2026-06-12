package com.lmlasmo.gioscito.schema.constraint.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.constraint.FutureConstraint;
import com.lmlasmo.gioscito.schema.type.DateTimeType;
import com.lmlasmo.gioscito.schema.type.DateType;

public class FutureConstraintParser implements FieldConstraintParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("future");
	}

	@Override
	public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
		if(value == null) {
			return new FieldConstraintParserResult<>(new FutureConstraint());
		}
		
		String strValue = value.toString();
		
		return TemporalConstraintHelper.parse(strValue, "Future", t -> new FutureConstraint(t));
	}

	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of(
				DateType.class,
				DateTimeType.class
				);
	}

}
