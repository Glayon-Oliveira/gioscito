package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.flow.content.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.flow.content.FieldValidationError;
import com.lmlasmo.gioscito.core.flow.content.FieldValidationResult;
import com.lmlasmo.gioscito.core.flow.content.compiler.FieldContentDispatcher;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.NestedContentSupport.NestedContentOption;
import com.lmlasmo.gioscito.core.flow.content.update.MapSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.StructSchema;
import com.lmlasmo.gioscito.core.schema.StructType;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StructContentValidatorFactory {
	
	public static FieldPropertyContentValidator create(FieldSchema field, PropertyContentValidatorFactory factory) {
		if(field.getType() instanceof StructType structType) {
			StructSchema structSchema = structType.getStructSchema();
			
			FieldPropertyContentValidator selfValidator = null;
			
			if(factory.containsOption(NestedContentOption.ON_STRUCT) && factory.supports(field)) {
				selfValidator = NullableContentValidatorFactory.create(field, factory);
			}
			
			Set<FieldSchema> nestedFields = new HashSet<>();
			Map<String, FieldPropertyContentValidator> validators = new HashMap<>();
			
			for(FieldSchema f: structSchema.getFields()) {
				FieldPropertyContentValidator validator = FieldContentDispatcher.dispatch(f, factory);
				
				if(validator == null) continue;
				
				nestedFields.add(f);
				validators.put(f.getName(), validator);
			}
			
			return new StructContentPropertyValidator(field.getName(), validators, selfValidator);
		}
		
		throw new IllegalArgumentException("The field must be struct type");
	}
	
	public static FieldConstraintContentValidator create(FieldSchema field, ConstraintContentValidatorFactory factory) {
		if(field.getType() instanceof StructType structType) {
			StructSchema structSchema = structType.getStructSchema();
			
			FieldConstraintContentValidator selfValidator = null;
			
			if(factory.containsOption(NestedContentOption.ON_STRUCT) && factory.supports(field)) {
				selfValidator = NullableContentValidatorFactory.create(field, factory);
			}
			
			Set<FieldSchema> nestedFields = new HashSet<>();
			Map<String, FieldConstraintContentValidator> validators = new HashMap<>();
			
			for(FieldSchema f: structSchema.getFields()) {
				FieldConstraintContentValidator validator = FieldContentDispatcher.dispatch(f, factory);
				
				if(validator == null) continue;
				
				nestedFields.add(f);
				validators.put(f.getName(), validator);
			}
			
			return new StructContentConstraintValidator(field.getName(), validators, selfValidator);
		}
		
		throw new IllegalArgumentException("The field must has struct type");
	}
	
	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class StructContentPropertyValidator implements FieldPropertyContentValidator {
		
		@NonNull private String fieldName;
		@NonNull private Map<String, FieldPropertyContentValidator> validators;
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
		
		@Override
		public FieldValidationResult validate(SetterElement setter) {
			FieldValidationResult result = FieldValidationResult.ok();
			
			if(selfValidator != null
				&& (setter instanceof MapSetterElement
					|| setter instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull())) {
				
				result = result.merge(selfValidator.validate(setter));
			}
			
			if(setter instanceof MapSetterElement mapSetter) {
				result = result.merge(validateMap(mapSetter));
			}
			
			return result;
		}
		
		public <T> FieldValidationResult validateMap(Map<String, T> value) {
			Function<Entry<String, T>, FieldValidationResult> validateFunc = (ey) -> {
				FieldPropertyContentValidator validator = validators.get(ey.getKey());
				
				if(validator == null) return FieldValidationResult.ok();
				
				return validator.validate(ey.getValue());
			};
			
			return StructContentValidatorFactory.validate(fieldName, value, validateFunc);
		}
		
	}
	
	@ToString
	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class StructContentConstraintValidator implements FieldConstraintContentValidator {
		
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
				result = result.merge(validateMap(content.toMap()));
			}else if(value instanceof Map<?,?> map) {
				result = result.merge(validateMap((Map<String, Object>) map));
			}
			
			return result;
		}
		
		@Override
		public FieldValidationResult validate(SetterElement setter) {
			FieldValidationResult result = FieldValidationResult.ok();
			
			if(selfValidator != null
				&& (setter instanceof MapSetterElement
					|| setter instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull())) {
				
				result = result.merge(selfValidator.validate(setter));
			}
			
			if(setter instanceof MapSetterElement mapSetter) {
				result = result.merge(validateMap(mapSetter));
			}
			
			return result;
		}
		
		public <T> FieldValidationResult validateMap(Map<String, T> value) {
			Function<Entry<String, T>, FieldValidationResult> validateFunc = (ey) -> {
				FieldConstraintContentValidator validator = validators.get(ey.getKey());
				
				if(validator == null) return FieldValidationResult.ok();
				
				return validator.validate(ey.getValue());
			};
			
			return StructContentValidatorFactory.validate(fieldName, value, validateFunc);
		}
		
	}
	
	private static <T> FieldValidationResult validate(String fieldName, Map<String, T> value, Function<Entry<String, T>, FieldValidationResult> validateFunc) {
		FieldValidationResult result = FieldValidationResult.ok();
		
		for(Entry<String, T> ey: value.entrySet()) {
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
