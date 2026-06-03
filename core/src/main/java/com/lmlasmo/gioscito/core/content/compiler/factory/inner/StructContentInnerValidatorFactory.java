package com.lmlasmo.gioscito.core.content.compiler.factory.inner;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.compiler.factory.ContentInnerSupport.ContentInnerOption;
import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StructContentInnerValidatorFactory {
	
	public static FieldPropertyContentValidator create(FieldScheme field, PropertyContentValidatorFactory factory) {
		if(field.getType() instanceof StructType structType) {
			StructScheme structScheme = structType.getStructScheme();
			
			FieldPropertyContentValidator selfValidator = null;
			
			if(factory.containsOption(ContentInnerOption.ON_STRUCT) && factory.supports(field)) {
				selfValidator = factory.create(field);
			}
			
			Set<FieldScheme> innerFields = new HashSet<>();
			Map<String, FieldPropertyContentValidator> innerValidators = new HashMap<>();
			
			for(FieldScheme f: structScheme.getFields()) {
				FieldPropertyContentValidator validator = FieldContentInnerFactory.create(f, factory);
				
				if(validator == null) continue;
				
				innerFields.add(f);
				innerValidators.put(f.getName(), validator);
			}
			
			return new StructContentInnerPropertyValidator(field.getName(), innerValidators, selfValidator);
		}
		
		throw new IllegalArgumentException("The field must be struct type");
	}
	
	public static FieldConstraintContentValidator create(FieldScheme field, ConstraintContentValidatorFactory factory) {
		if(field.getType() instanceof StructType structType) {
			StructScheme structScheme = structType.getStructScheme();
			
			FieldConstraintContentValidator selfValidator = null;
			
			if(factory.containsOption(ContentInnerOption.ON_STRUCT) && factory.supports(field)) {
				selfValidator = factory.create(field);
			}
			
			Set<FieldScheme> innerFields = new HashSet<>();
			Map<String, FieldConstraintContentValidator> innerValidators = new HashMap<>();
			
			for(FieldScheme f: structScheme.getFields()) {
				FieldConstraintContentValidator validator = FieldContentInnerFactory.create(f, factory);
				
				if(validator == null) continue;
				
				innerFields.add(f);
				innerValidators.put(f.getName(), validator);
			}
			
			return new StructContentInnerConstraintValidator(field.getName(), innerValidators, selfValidator);
		}
		
		throw new IllegalArgumentException("The field must has struct type");
	}
	
	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class StructContentInnerPropertyValidator implements FieldPropertyContentValidator {
		
		@NonNull private String fieldName;
		@NonNull private Map<String, FieldPropertyContentValidator> innerValidators;
		private FieldPropertyContentValidator selfValidator;

		@SuppressWarnings("unchecked")
		@Override
		public FieldValidationResult validate(Object value) {
			FieldValidationResult result = FieldValidationResult.ok();
			
			if(selfValidator != null) {
				result = result.merge(selfValidator.validate(value));
			}
			
			if(value instanceof Content content) {
				result = result.merge(validate(content.toMap()));
			}else if(value instanceof Map<?,?> map) {
				result = result.merge(validate((Map<String, Object>) map));
			}
			
			return result;
		}
		
		public FieldValidationResult validate(Map<String, Object> value) {
			Function<Entry<String, Object>, FieldValidationResult> validateFunc = (ey) -> {
				FieldPropertyContentValidator validator = innerValidators.get(ey.getKey());
				
				if(validator == null) return null;
				
				return validator.validate(ey.getValue());
			};
			
			return StructContentInnerValidatorFactory.validate(fieldName, value, validateFunc);
		}
		
	}
	
	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class StructContentInnerConstraintValidator implements FieldConstraintContentValidator {
		
		@NonNull private String fieldName;
		@NonNull private Map<String, FieldConstraintContentValidator> validators;
		private FieldConstraintContentValidator selfValidator;

		@SuppressWarnings("unchecked")
		@Override
		public FieldValidationResult validate(Object value) {
			FieldValidationResult result = FieldValidationResult.ok();
			
			if(selfValidator != null) {
				result = result.merge(selfValidator.validate(value));
			}
			
			if(value instanceof Content content) {
				result = result.merge(validate(content.toMap()));
			}else if(value instanceof Map<?,?> map) {
				result = result.merge(validate((Map<String, Object>) map));
			}
			
			return result;
		}
		
		public FieldValidationResult validate(Map<String, Object> value) {
			Function<Entry<String, Object>, FieldValidationResult> validateFunc = (ey) -> {
				FieldConstraintContentValidator validator = validators.get(ey.getKey());
				
				if(validator == null) return null;
				
				return validator.validate(ey.getValue());
			};
			
			return StructContentInnerValidatorFactory.validate(fieldName, value, validateFunc);
		}
		
	}
	
	private static FieldValidationResult validate(String fieldName, Map<String, Object> value, Function<Entry<String, Object>, FieldValidationResult> validateFunc) {
		FieldValidationResult result = FieldValidationResult.ok();
		
		for(Entry<String, Object> ey: value.entrySet()) {
			FieldValidationResult innerResult = validateFunc.apply(ey);
			
			if(innerResult == null) continue;
			
			if(innerResult.failure()) {
				Set<FieldValidationError> errors = new HashSet<>();
				
				for(FieldValidationError err: innerResult.getErrors()) {
					String name = String.join(".", fieldName, err.getName());
					
					errors.add(new FieldValidationError(name, err.getMessage()));
				}
				
				innerResult = FieldValidationResult.fail(errors);
			}
			
			result = result.merge(innerResult);
		}
		
		return result;
	}
	
}
