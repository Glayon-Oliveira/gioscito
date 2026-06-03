package com.lmlasmo.gioscito.core.content.compiler.factory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.content.compiler.FieldContentDispatcher;
import com.lmlasmo.gioscito.core.content.compiler.factory.NestedContentSupport.NestedContentOption;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArrayContentValidatorFactory {

	public static FieldPropertyContentValidator create(FieldSchema field, PropertyContentValidatorFactory factory) {
		if(field.getType() instanceof ArrayType arrayType) {
			FieldPropertyContentValidator selfValidator = null;
			
			if(factory.containsOption(NestedContentOption.ON_ARRAY) && factory.supports(field)) {
				selfValidator = factory.create(field);
			}
			
			FieldType subType = arrayType.getSubType();
			
			FieldSchema nestedField = new FieldSchema(
					field.getName(),
					subType,
					field.getProperties(),
					field.getConstraints()
					);
			
			FieldPropertyContentValidator validator = FieldContentDispatcher.dispatch(nestedField, factory);
			
			if(validator == null && selfValidator == null) {
				return null;
			}else if(validator == null) {
				return selfValidator;
			}
			
			return new ArrayContentPropertyValidator(field.getName(), validator, selfValidator);
		}
		
		throw new IllegalArgumentException("The field must has array type");
	}
	
	public static FieldConstraintContentValidator create(FieldSchema field, ConstraintContentValidatorFactory factory) {
		if(field.getType() instanceof ArrayType arrayType) {
			FieldType subType = arrayType.getSubType();
			
			FieldConstraintContentValidator selfValidator = null;
			
			if(factory.containsOption(NestedContentOption.ON_ARRAY) && factory.supports(field)) {
				selfValidator = factory.create(field);
			}
			
			FieldSchema nestedField = new FieldSchema(
					arrayType.getName(),
					subType,
					field.getProperties(),
					field.getConstraints()
					);
			
			FieldConstraintContentValidator validator = FieldContentDispatcher.dispatch(nestedField, factory);
			
			if(validator == null && selfValidator == null) {
				return null;
			}else if(validator == null) {
				return selfValidator;
			}
			
			return new ArrayContentConstraintValidator(field.getName(), validator, selfValidator);
		}
		
		throw new IllegalArgumentException("The field must be array type");
	}
	
	@ToString
	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class ArrayContentPropertyValidator implements FieldPropertyContentValidator {
		
		@NonNull private String fieldName;
		@NonNull private FieldPropertyContentValidator validator;
		private FieldPropertyContentValidator selfValidator;

		@Override
		public FieldValidationResult validate(Object value) {
			FieldValidationResult result = FieldValidationResult.ok();
			
			if(selfValidator != null) {
				result = result.merge(selfValidator.validate(value));
			}
			
			if(value instanceof Collection<?> array) {
				result = result.merge(ArrayContentValidatorFactory.validate(
						fieldName,
						array,
						validator::validate)
						);
			}
			
			return result;
		}
		
	}
	
	@ToString
	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class ArrayContentConstraintValidator implements FieldConstraintContentValidator {
		
		@NonNull private String fieldName;
		@NonNull private FieldConstraintContentValidator validator;
		private FieldConstraintContentValidator selfValidator;

		@Override
		public FieldValidationResult validate(Object value) {
			FieldValidationResult result = FieldValidationResult.ok();
			
			if(selfValidator != null) {
				result = result.merge(selfValidator.validate(value));
			}
			
			if(value instanceof Collection<?> array) {
				result = result.merge(ArrayContentValidatorFactory.validate(
						fieldName,
						array,
						validator::validate
						));
			}
			
			return result;
		}
		
	}
	
	private static FieldValidationResult validate(String fieldName, Collection<?> array,
			Function<Object, FieldValidationResult> validateFunc) {
		
		List<FieldValidationError> resultErrors = new ArrayList<>();
		int index = 0;
		
		for(Object item: array) {
			FieldValidationResult result = validateFunc.apply(item);
			
			if(result.successful()) continue;
			
			for(FieldValidationError error: result.getErrors()) {
				String indexedFieldName = fieldName + "[" + index + "]";
				String subName = error.getName();							
				
				String errorName = (subName.startsWith(fieldName))
						? subName.replaceFirst(fieldName, indexedFieldName)
						: indexedFieldName;
				
				resultErrors.add(new FieldValidationError(errorName, error.getMessage()));
			}
			
			index++;
		}
		
		return (resultErrors.isEmpty())
				? FieldValidationResult.ok()
				: FieldValidationResult.fail(resultErrors);
	}
	
}
