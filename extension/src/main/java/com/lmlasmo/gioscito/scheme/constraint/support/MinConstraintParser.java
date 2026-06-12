package com.lmlasmo.gioscito.scheme.constraint.support;

import static com.lmlasmo.gioscito.scheme.constraint.support.NumberConstraintHelper.NUMERIC_REGEX;

import java.math.BigDecimal;
import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.constraint.MinConstraint;
import com.lmlasmo.gioscito.scheme.type.DecimalType;
import com.lmlasmo.gioscito.scheme.type.IntegerType;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

public class MinConstraintParser implements FieldConstraintParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("min");
	}

	@Override
	public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
		if(value == null) { 
			return ResultErrorHelper.mountConstraintError("Min", "Must be not null. Expected a integer value");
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
			return ResultErrorHelper.mountConstraintError("Min", "Class " + value.getClass() + " is not supported");
		}
		
		return new FieldConstraintParserResult<>(new MinConstraint(numberValue));
	}

	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of(
				IntegerType.class,
				DecimalType.class
				);
	}

}
