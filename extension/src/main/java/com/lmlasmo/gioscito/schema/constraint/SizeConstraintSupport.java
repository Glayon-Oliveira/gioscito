package com.lmlasmo.gioscito.schema.constraint;

import java.util.Map;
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
import com.lmlasmo.gioscito.schema.type.StringType;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SizeConstraintSupport {
	
	public static class ConstraintParser implements FieldConstraintParser {
		
		@Override
		public boolean matcher(String key) {
			return key.equals("size");
		}

		@Override
		public FieldConstraintParserResult<? extends FieldConstraint> parse(Object value) {
			if(value == null) {
			    return mountError("Expected options 'min' and/or 'max'");
			}
			
			if(value instanceof Map<?,?> map) {
				if(!Set.of("min","max").containsAll(map.keySet())) {
					return mountError("Expected only the supported options: 'min' and 'max'");
				}
				
				Object min = map.get("min");
				Object max = map.get("max");
				
				try {
					Integer integerMin = (min == null)
							? null
							: Integer.parseInt(min.toString());
					
					Integer integerMax = (max == null)
							? null
							: Integer.parseInt(max.toString());
					
					if(min == null && max == null) {
					    return mountError("At least one of 'min' or 'max' must be provided");
					}
					
					if(integerMin != null && integerMin < 0) {
						return mountError("The 'min' value must be positive or zero");
					}
					
					if(integerMax != null && integerMax < integerMin) {
						return mountError("The 'max' value must be greater than or equals 'min' value");
					}
					
					return new FieldConstraintParserResult<>(new SizeConstraint(integerMin, integerMax));
				}catch(NumberFormatException e) {
					return mountError("The 'min' and 'max' values must be numbers");
				}
			}else {
				return mountError("Unsupported value type: " + value.getClass().getName());
			}
		}
		
		@Override
		public Set<Class<? extends FieldType>> supportedTypes() {
			return Set.of(StringType.class);
		}
		
		private FieldConstraintParserResult<? extends FieldConstraint> mountError(String message) {
			return ResultErrorHelper.mountConstraintError("Size", message);
		}
		
	}

	
	
	public static class ValidatorFactory implements ConstraintContentValidatorFactory {
		
		@Override
		public FieldConstraintContentValidator create(FieldSchema fieldSchema) {
			String fieldName = fieldSchema.getName();
			
			SizeConstraint size = fieldSchema.getConstraints().stream()
					.filter(SizeConstraint.class::isInstance)
					.map(SizeConstraint.class::cast)
					.findFirst()
					.get();
			
			int min = size.getMin();
			int max = size.getMax();
			
			return value -> {
				if(value == null) return FieldValidationResult.ok();
				
				int length = value.toString().length();
				
				if(length < min || length > max) {
					return FieldValidationResult.fail(
							new FieldValidationError(
									fieldName,
									"The length must be between %d and %d".formatted(min, max) 
									));
				}
				
				
				return FieldValidationResult.ok();
			};
		}

		@Override
		public boolean supports(FieldConstraint constraint) {
			return constraint instanceof SizeConstraint;
		}
	}

}
