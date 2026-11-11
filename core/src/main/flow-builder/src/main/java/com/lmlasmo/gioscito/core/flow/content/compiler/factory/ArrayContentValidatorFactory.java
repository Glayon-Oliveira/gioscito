package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.flow.content.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.flow.content.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.flow.content.FieldValidationError;
import com.lmlasmo.gioscito.core.flow.content.FieldValidationResult;
import com.lmlasmo.gioscito.core.flow.content.compiler.FieldContentDispatcher;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.NestedContentSupport.NestedContentOption;
import com.lmlasmo.gioscito.core.flow.content.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SuperSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;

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
				selfValidator = NullableContentValidatorFactory.create(field, factory);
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
				selfValidator = NullableContentValidatorFactory.create(field, factory);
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
						null,
						validator::validate)
						);
			}
			
			return result;
		}
		
		@Override
		public FieldValidationResult validate(SetterElement setter) {
			FieldValidationResult result = FieldValidationResult.ok();
			
			if(selfValidator != null
				&& (setter instanceof ArraySetterElement
					|| setter instanceof SuperSetterElement
					|| setter instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull())) {
				
				result = result.merge(selfValidator.validate(setter));
			}
			
			if(setter instanceof ArraySetterElement arraySetter) {
				result = result.merge(ArrayContentValidatorFactory.validate(
						fieldName,
						arraySetter,
						null,
						validator::validate
						));
			}else if(setter instanceof IndexSetterElement indexSetter) {
				return ArrayContentValidatorFactory.validate(
						fieldName,
						List.of(indexSetter.getSubElement()),
						indexSetter.getIndex(),
						validator::validate
						);
			}else if(setter instanceof AppendSetterElement appendSetter) {
				return ArrayContentValidatorFactory.validate(
						fieldName,
						List.of(appendSetter.getSubElement()),
						"+",
						validator::validate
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
						null,
						validator::validate
						));
			}
			
			return result;
		}
		
		@Override
		public FieldValidationResult validate(SetterElement setter) {
			FieldValidationResult result = FieldValidationResult.ok();
			
			if(selfValidator != null
				&& (setter instanceof ArraySetterElement || setter instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull())) {
				
				result = result.merge(selfValidator.validate(setter));
			}
			
			if(setter instanceof ArraySetterElement arraySetter) {
				result = result.merge(ArrayContentValidatorFactory.validate(
						fieldName,
						arraySetter,
						null,
						validator::validate
						));
			}else if(setter instanceof IndexSetterElement indexSetter) {
				return ArrayContentValidatorFactory.validate(
						fieldName,
						List.of(indexSetter.getSubElement()),
						indexSetter.getIndex(),
						validator::validate
						);
			}else if(setter instanceof AppendSetterElement appendSetter) {
				return ArrayContentValidatorFactory.validate(
						fieldName,
						List.of(appendSetter.getSubElement()),
						"+",
						validator::validate
						);
			}
			
			return result;
		}
		
	}
	
	
	private static <T> FieldValidationResult validate(String fieldName, Collection<T> array, Object indexOrAppend,
			Function<Object, FieldValidationResult> validateFunc) {
		
		List<FieldValidationError> resultErrors = new ArrayList<>();
		int index = 0;
		
		for(T item: array) {
			FieldValidationResult result = validateFunc.apply(item);
			
			if(result.successful()) continue;
			
			for(FieldValidationError error: result.getErrors()) {
				String indexedFieldName = indexOrAppend != null
						? fieldName + "[" + indexOrAppend.toString() + "]"
						: fieldName + "[" + index + "]";
				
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
