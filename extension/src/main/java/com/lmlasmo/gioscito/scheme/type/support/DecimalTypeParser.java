package com.lmlasmo.gioscito.scheme.type.support;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.type.DecimalType;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

public class DecimalTypeParser implements FieldTypeParser {

	private static final String REGEX = "^([1-9]\\d+)\\s*;\\s*(\\d+)\\s*$";
	private static final Pattern PATTERN = Pattern.compile(REGEX);
	
	@Override
	public boolean matcher(String key) {
		return key.startsWith("decimal:") || key.equals("decimal");
	}

	@Override
	public FieldTypeParserResult<? extends FieldType> parse(Object value) {
		if(value.equals("decimal")) {
			return new FieldTypeParserResult<>(new DecimalType());
		}
		
		String strValue = value.toString().replaceFirst("decimal:", "");
		
		Matcher matcher = PATTERN.matcher(strValue);
		
		if(!matcher.matches()) {
			return mountError("Invalid decimal definition. Expected 'decimal:precision;scale' or 'decimal'");
		}
		
		int precision = Integer.parseInt(matcher.group(1));
		
		int scale = Integer.parseInt(matcher.group(2));
		
		if(precision >= 1000) {
			return mountError("The max value of precision is 999");
		}
		
		if(scale >= 999) {
			return mountError("The max value of scale is 998");
		}
		
		if(precision <= scale) {
			return mountError("Precision must be greater than scale");
		}
		
		return new FieldTypeParserResult<>(new DecimalType(precision, scale));
	}
	
	private FieldTypeParserResult<? extends FieldType> mountError(String message) {
		return ResultErrorHelper.mountTypeError("Decimal", message);
	}

}
