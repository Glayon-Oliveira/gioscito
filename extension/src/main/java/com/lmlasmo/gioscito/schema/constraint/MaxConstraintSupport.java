package com.lmlasmo.gioscito.schema.constraint;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.type.DecimalType;
import com.lmlasmo.gioscito.schema.type.IntegerType;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MaxConstraintSupport {
	
	private static final String NUMERIC_REGEX = "^-?\\d+(\\.\\d+)?$";
	
	public static class ConstraintParser implements FieldConstraintParser {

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
	
	
	
	public static class ValidatorFactory implements ConstraintContentValidatorFactory {

		@Override
		public FieldConstraintContentValidator create(FieldSchema fieldSchema) {
			String fieldName = fieldSchema.getName();
			
			MaxConstraint max = fieldSchema.getConstraints().stream()
					.filter(MaxConstraint.class::isInstance)
					.map(MaxConstraint.class::cast)
					.findFirst()
					.get();
			
			return value -> {
				if(value == null) return FieldValidationResult.ok();
				
				boolean isValid = false;
				
				if(value instanceof Number numberValue) {
					isValid = isLessOrEqualThan(numberValue, max.getValue());
				}else if(value instanceof String str && str.matches(NUMERIC_REGEX)) {
					isValid = isLessOrEqualThan(new BigDecimal(str), max.getValue());
				}else {
					return FieldValidationResult.fail(
							new FieldValidationError(fieldName, "It was not possible to compare the value " + value)
							);
				}
				
				return isValid 
						? FieldValidationResult.ok()
						: FieldValidationResult.fail(
								new FieldValidationError(fieldName, "The value %s is greater than %s".formatted(value, max.getValue()))
								);
			};
		}

		@Override
		public boolean supports(FieldConstraint constraint) {
			return constraint instanceof MaxConstraint;
		}
		
		private static boolean isLessOrEqualThan(Number target, Number reference) {
			return toBigDecimal(target).compareTo(toBigDecimal(reference)) <=0;
		}
		
		private static BigDecimal toBigDecimal(Number value) {
			if(value instanceof BigDecimal bDecimal) return bDecimal;
			if(value instanceof BigInteger bInteger) return new BigDecimal(bInteger);
			
			return new BigDecimal(value.toString());
		}

	}

}
