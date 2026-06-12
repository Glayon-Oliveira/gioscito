package com.lmlasmo.gioscito.scheme.constraint.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.constraint.PastConstraint;
import com.lmlasmo.gioscito.scheme.type.DateTimeType;
import com.lmlasmo.gioscito.scheme.type.DateType;

public class PastConstraintParser implements FieldConstraintParser {
	
	@Override
	public boolean matcher(String key) {
		return key.equals("past");
	}

	@Override
	public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
		if(value == null) {
			return new FieldConstraintParserResult<>(new PastConstraint());
		}
		
		String strValue = value.toString();
		
		return TemporalConstraintHelper.parse(strValue, "Past", t -> new PastConstraint(t));
	}
	
	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of(
				DateType.class,
				DateTimeType.class
				);
	}

}
