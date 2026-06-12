package com.lmlasmo.gioscito.scheme.type.support;

import java.util.Arrays;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.type.DateTimeType;
import com.lmlasmo.gioscito.scheme.type.DateTimeType.DateTimeMode;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

public class DateTimeTypeParser implements FieldTypeParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("datetime") || key.equals("date_time") ||
				key.startsWith("datetime:") || key.startsWith("date_time:");
	}

	@Override
	public FieldTypeParserResult<? extends FieldType> parse(Object value) {
		String strValue = value.toString()
				.replaceFirst("date_time", "datetime")
				.trim();
		
		if(strValue.startsWith("datetime:")) {
			String option = strValue.replaceFirst("datetime:", "");
			
			if(option.isBlank()) {
				return ResultErrorHelper.mountTypeError("Datetime", "Option cannot be blank. Expected a option from: " + Arrays.toString(DateTimeMode.values()));
			}
			
			try {
				DateTimeMode mode = DateTimeMode.valueOf(option.toUpperCase());
				
				return new FieldTypeParserResult<>(new DateTimeType(mode));
			}catch(Exception e) {
				return ResultErrorHelper.mountTypeError("Datetime", "Expected a option from: " + Arrays.toString(DateTimeMode.values()));
			}
		}
		
		return new FieldTypeParserResult<>(new DateTimeType());
	}

}
