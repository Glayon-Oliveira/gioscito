package com.lmlasmo.gioscito.scheme.constraint;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.FieldSchemeValidator;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.scheme.type.DecimalType;
import com.lmlasmo.gioscito.scheme.type.IntegerType;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MinConstraintSupport {
	
	private static final String NUMERIC_REGEX = "^-?\\d+(\\.\\d+)?$";
	
	private static BigDecimal toBigDecimal(Number value) {
		if(value instanceof BigDecimal bDecimal) return bDecimal;
		if(value instanceof BigInteger bInteger) return new BigDecimal(bInteger);
		
		return new BigDecimal(value.toString());
	}
	
	public static class ConstraintParser implements FieldConstraintParser {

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
	
	
	
	public static class ValidatorFactory implements ConstraintContentValidatorFactory {

		@Override
		public FieldConstraintContentValidator create(FieldScheme fieldScheme) {
			String fieldName = fieldScheme.getName();
			
			MinConstraint min = fieldScheme.getConstraints().stream()
					.filter(MinConstraint.class::isInstance)
					.map(MinConstraint.class::cast)
					.findFirst()
					.get();
			
			return value -> {
				if(value == null) return FieldValidationResult.ok();
				
				boolean isValid = false;
				
				if(value instanceof Number numberValue) {
					isValid = isGreaterOrEqualThan(numberValue, min.getValue());
				}else if(value instanceof String str && str.matches(NUMERIC_REGEX)) {
					isValid = isGreaterOrEqualThan(new BigDecimal(str), min.getValue());
				}else {
					return FieldValidationResult.fail(
							new FieldValidationError(fieldName, "It was not possible to compare the value " + value)
							);
				}
				
				return isValid 
						? FieldValidationResult.ok()
						: FieldValidationResult.fail(
								new FieldValidationError(fieldName, "The %s value is less than %s".formatted(value, min.getValue()))
								);
			};
		}

		@Override
		public boolean supports(FieldConstraint constraint) {
			return constraint instanceof MinConstraint;
		}
		
		private static boolean isGreaterOrEqualThan(Number target, Number reference) {
			return toBigDecimal(target).compareTo(toBigDecimal(reference)) >=0;
		}

	}
	
	
	
	public static class SchemeValidator implements FieldSchemeValidator {

		@Override
		public ComponentValidationResult validate(FullScheme scheme) {
			ComponentValidationResult result = scheme.getCollections()
					.stream()
					.flatMap(c -> c.getFields().stream())
					.map(f -> validate(scheme, f))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			if(result.isFailure()) return result;
			
			result = scheme.getStructs()
					.stream()
					.flatMap(c -> c.getFields().stream())
					.map(f -> validate(scheme, f))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			return result;
		}

		@Override
		public ComponentValidationResult validate(FullScheme scheme, FieldScheme fieldScheme) {
			MaxConstraint maxConstraint = fieldScheme.getConstraints()
					.stream()
					.filter(MaxConstraint.class::isInstance)
					.map(MaxConstraint.class::cast)
					.findFirst()
					.orElse(null);
			
			MinConstraint minConstraint = fieldScheme.getConstraints()
					.stream()
					.filter(MinConstraint.class::isInstance)
					.map(MinConstraint.class::cast)
					.findFirst()
					.orElse(null);
			
			if(minConstraint == null || maxConstraint == null) return ComponentValidationResult.ok();
			
			BigDecimal maxConstraintValue = toBigDecimal(maxConstraint.getValue()); 
			BigDecimal minConstraintValue = toBigDecimal(minConstraint.getValue());
			
			if(minConstraintValue.compareTo(maxConstraintValue) > 0) {
				ComponentValidationError error = new ComponentValidationError(
						"'%s' field: Min".formatted(fieldScheme.getName()),
						"The min value must be less or equal than max, but: %s > %s".formatted(minConstraintValue, maxConstraintValue)
						);
				
				return ComponentValidationResult.fail(error);
			}
			
			return ComponentValidationResult.ok();
		}

	}

}
