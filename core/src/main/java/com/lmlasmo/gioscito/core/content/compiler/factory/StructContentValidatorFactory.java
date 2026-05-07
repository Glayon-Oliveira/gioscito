package com.lmlasmo.gioscito.core.content.compiler.factory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.content.compiler.FieldContentDispatcher;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StructContentValidatorFactory {
	
	public static FieldPropertyContentValidator create(FieldSchema field, PropertyContentValidatorFactory factory) {
		if(field.getType() instanceof StructType structType) {
			StructSchema structSchema = structType.getStructSchema();
			
			Set<FieldSchema> nestedFields = new HashSet<>();
			Map<String, FieldPropertyContentValidator> validators = new HashMap<>();
			
			for(FieldSchema f: structSchema.getFields()) {
				FieldPropertyContentValidator validator = FieldContentDispatcher.dispatch(f, factory);
				
				if(validator == null) continue;
				
				nestedFields.add(f);
				validators.put(f.getName(), validator);
			}
			
			return new StructContentPropertyValidator(field.getName(), validators);
		}
		
		throw new IllegalArgumentException("The field must be struct type");
	}
	
	public static FieldConstraintContentValidator create(FieldSchema field, ConstraintContentValidatorFactory factory) {
		if(field.getType() instanceof StructType structType) {
			StructSchema structSchema = structType.getStructSchema();
			
			Set<FieldSchema> nestedFields = new HashSet<>();
			Map<String, FieldConstraintContentValidator> validators = new HashMap<>();
			
			for(FieldSchema f: structSchema.getFields()) {
				FieldConstraintContentValidator validator = FieldContentDispatcher.dispatch(f, factory);
				
				if(validator == null) continue;
				
				nestedFields.add(f);
				validators.put(f.getName(), validator);
			}
			
			return new StructContentConstraintValidator(field.getName(), validators);
		}
		
		throw new IllegalArgumentException("The field must has struct type");
	}
	
	@RequiredArgsConstructor
	public static class StructContentPropertyValidator implements FieldPropertyContentValidator {
		
		@NonNull private String fieldName;
		@NonNull private Map<String, FieldPropertyContentValidator> validators;

		@SuppressWarnings("unchecked")
		@Override
		public FieldValidationResult validate(Object value) {
			if(value instanceof Content content) {
				return validate(content.toMap());
			}else if(value instanceof Map<?,?> map) {
				return validate((Map<String, Object>) map);
			}
			
			return FieldValidationResult.ok();
		}
		
		public FieldValidationResult validate(Map<String, Object> value) {
			Function<Entry<String, Object>, FieldValidationResult> validateFunc = (ey) -> {
				FieldPropertyContentValidator validator = validators.get(ey.getKey());
				
				if(validator == null) return null;
				
				return validator.validate(ey.getValue());
			};
			
			return StructContentValidatorFactory.validate(fieldName, value, validateFunc);
		}
		
	}
	
	@RequiredArgsConstructor
	public static class StructContentConstraintValidator implements FieldConstraintContentValidator {
		
		@NonNull private String fieldName;
		@NonNull private Map<String, FieldConstraintContentValidator> validators;

		@SuppressWarnings("unchecked")
		@Override
		public FieldValidationResult validate(Object value) {
			if(value instanceof Content content) {
				return validate(content.toMap());
			}else if(value instanceof Map<?,?> map) {
				return validate((Map<String, Object>) map);
			}
			
			return FieldValidationResult.ok();
		}
		
		public FieldValidationResult validate(Map<String, Object> value) {
			Function<Entry<String, Object>, FieldValidationResult> validateFunc = (ey) -> {
				FieldConstraintContentValidator validator = validators.get(ey.getKey());
				
				if(validator == null) return null;
				
				return validator.validate(ey.getValue());
			};
			
			return StructContentValidatorFactory.validate(fieldName, value, validateFunc);
		}
		
	}
	
	private static FieldValidationResult validate(String fieldName, Map<String, Object> value, Function<Entry<String, Object>, FieldValidationResult> validateFunc) {
		FieldValidationResult result = FieldValidationResult.ok();
		
		for(Entry<String, Object> ey: value.entrySet()) {
			FieldValidationResult nestedResult = validateFunc.apply(ey);
			
			if(nestedResult == null) continue;
			
			if(nestedResult.failure()) {
				Set<FieldValidationError> errors = new HashSet<>();
				
				for(FieldValidationError err: nestedResult.getErrors()) {
					String name = String.join(".", fieldName, err.getName());
					
					errors.add(new FieldValidationError(name, err.getMessage()));
				}
				
				nestedResult = FieldValidationResult.fail(errors);
			}
			
			result = result.merge(nestedResult);
		}
		
		return result;
	}
	
}
