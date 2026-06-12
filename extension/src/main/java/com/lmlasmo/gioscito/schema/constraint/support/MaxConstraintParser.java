package com.lmlasmo.gioscito.schema.constraint.support;

import static com.lmlasmo.gioscito.schema.constraint.support.NumberConstraintHelper.NUMERIC_REGEX;

import java.math.BigDecimal;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.constraint.MaxConstraint;
import com.lmlasmo.gioscito.schema.type.DecimalType;
import com.lmlasmo.gioscito.schema.type.IntegerType;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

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
