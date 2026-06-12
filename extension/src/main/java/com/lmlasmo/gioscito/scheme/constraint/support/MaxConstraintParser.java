package com.lmlasmo.gioscito.scheme.constraint.support;

import static com.lmlasmo.gioscito.scheme.constraint.support.NumberConstraintHelper.NUMERIC_REGEX;

import java.math.BigDecimal;
import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.constraint.MaxConstraint;
import com.lmlasmo.gioscito.scheme.type.DecimalType;
import com.lmlasmo.gioscito.scheme.type.IntegerType;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

public class MaxConstraintParser implements FieldConstraintParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("max");
	}

	@Override
	public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
		if(value == null) {
			return ResultErrorHelper.mountConstraintError("Max", "Must be not null. Expected a integer value");
		}
		
		Number numberValue = null;
		
		if(value instanceof Number) {
			numberValue = (Number) value;
		}else if(value instanceof String valueStr && valueStr.matches(NUMERIC_REGEX)) {
			try {
				numberValue = Double.parseDouble(valueStr);
			}catch(NumberFormatException e) {
				numberValue = new BigDecimal(valueStr);
			}
		}else {
			return ResultErrorHelper.mountConstraintError("Max", "Class " + value.getClass() + " is not supported");
		}
		
		return new FieldConstraintParserResult<>(new MaxConstraint(numberValue));
	}

	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of(
				IntegerType.class,
				DecimalType.class
				);
	}

}
