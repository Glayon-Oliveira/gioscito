package com.lmlasmo.gioscito.scheme.constraint.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.constraint.FutureConstraint;
import com.lmlasmo.gioscito.scheme.type.DateTimeType;
import com.lmlasmo.gioscito.scheme.type.DateType;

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
