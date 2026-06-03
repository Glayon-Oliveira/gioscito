package com.lmlasmo.gioscito.schema.type;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DecimalTypeSupport {
	
	public static class TypeParser implements FieldTypeParser {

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
	
	
	
	public static class ParserFactory implements FieldContentParserFactory {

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

}
