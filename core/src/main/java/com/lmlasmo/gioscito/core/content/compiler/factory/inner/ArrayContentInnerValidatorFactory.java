package com.lmlasmo.gioscito.core.content.compiler.factory.inner;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArrayContentInnerValidatorFactory {

	public static FieldPropertyContentValidator create(FieldScheme field, PropertyContentValidatorFactory factory) {
		if(field.getType() instanceof ArrayType arrayType) {
			FieldType subType = arrayType.getSubType();
			
			FieldScheme innerField = new FieldScheme(
					arrayType.getName(),
					subType,
					field.getProperties(),
					field.getConstraints()
					);
			
			FieldPropertyContentValidator validator = FieldContentInnerFactory.create(innerField, factory);
			
			if(validator == null) return null;
			
			return new ArrayContentInnerPropertyValidator(field.getName(), validator);
		}
		
		throw new IllegalArgumentException("The field must has array type");
	}
	
	public static FieldConstraintContentValidator create(FieldScheme field, ConstraintContentValidatorFactory factory) {
		if(field.getType() instanceof ArrayType arrayType) {
			FieldType subType = arrayType.getSubType();
			
			FieldScheme innerField = new FieldScheme(
					arrayType.getName(),
					subType,
					field.getProperties(),
					field.getConstraints()
					);
			
			FieldConstraintContentValidator validator = FieldContentInnerFactory.create(innerField, factory);
			
			if(validator == null) return null;
			
			return new ArrayContentInnerConstraintValidator(field.getName(), validator);
		}
		
		throw new IllegalArgumentException("The field must be array type");
	}
	
	@RequiredArgsConstructor
	public static class ArrayContentInnerPropertyValidator implements FieldPropertyContentValidator {
		
		@NonNull private String fieldName;
		@NonNull private FieldPropertyContentValidator validator;

		@Override
		public FieldValidationResult validate(Object value) {
			if(value instanceof Collection<?> array) {
				return ArrayContentInnerValidatorFactory.validate(fieldName, array, validator::validate);
			}
			
			return FieldValidationResult.ok();
		}
		
	}
	
	@RequiredArgsConstructor
	public static class ArrayContentInnerConstraintValidator implements FieldConstraintContentValidator {
		
		@NonNull private String fieldName;
		@NonNull private FieldConstraintContentValidator validator;

		@Override
		public FieldValidationResult validate(Object value) {
			if(value instanceof Collection<?> array) {
				return ArrayContentInnerValidatorFactory.validate(fieldName, array, validator::validate);
			}
			
			return FieldValidationResult.ok();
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
