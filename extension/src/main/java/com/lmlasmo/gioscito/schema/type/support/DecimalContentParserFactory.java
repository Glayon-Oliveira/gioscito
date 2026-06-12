package com.lmlasmo.gioscito.schema.type.support;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.type.DecimalType;

public class DecimalContentParserFactory implements FieldContentParserFactory {

	@Override
	public FieldContentParser create(FieldSchema fieldSchema) {
		String name = fieldSchema.getName();
		DecimalType decimal = (DecimalType) fieldSchema.getType();
		
		Integer precision = decimal.getPrecision();
		Integer scale = decimal.getScale();
		
		return value -> {
			if(value == null) return ParserResult.ok(value);
			
			try {
				if(value instanceof Number numberValue) {
					return ParserResult.ok(parse(numberValue, precision, scale));
				}
				
				if(value instanceof String str && str.matches("^-?\\d+(\\.\\d+)?$")) {
					return ParserResult.ok(parse(str, precision, scale));
				}
				
				return ParserResult.fail(new ParserError(name, "Value must be a decimal number"));
			}catch(NumberFormatException e) {
				return new ParserResult(new ParserError(name, e.getMessage()));
			}
		};
	}

	@Override
	public boolean supports(FieldType type) {
		return type instanceof DecimalType;
	}
	
	private static Number parse(Number value, Integer precision, Integer scale) {
		if(precision == null && scale == null) {
			return value.doubleValue();
		}
		
		if(value instanceof BigDecimal bDecimal) {
			return parse(bDecimal, precision, scale);
		}
		
		if(value instanceof BigInteger bInteger) {
			return parse(new BigDecimal(bInteger), precision, scale);
		}
		
		return parse(new BigDecimal(value.toString()), precision, scale);
	}
	
	private static Number parse(String value, Integer precision, Integer scale) {
		try {
			if(precision == null && scale == null) {
				return Double.parseDouble(value);
			}
		}catch(ArithmeticException e) {}
		
		return parse(new BigDecimal(value), precision, scale);
	}
	
	private static Number parse(BigDecimal value, Integer precision, Integer scale) {
		value = (precision != null)
				? new BigDecimal(value.toString(), new MathContext(precision))
				: new BigDecimal(value.toString());
		
		if(scale != null) value = value.setScale(scale, RoundingMode.HALF_UP);
		
		return value;
	}

}
