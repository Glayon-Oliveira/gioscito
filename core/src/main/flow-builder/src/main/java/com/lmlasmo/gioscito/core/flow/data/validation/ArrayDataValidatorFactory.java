package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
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
public final class ArrayDataValidatorFactory {

	public static FieldDataValidator create(FieldSchema field, FieldDataValidatorFactory factory) {
		if(field.getType() instanceof ArrayType arrayType) {
			FieldType subType = arrayType.getSubType();
			
			FieldDataValidator selfValidator = null;
			
			if(factory.containsOption(NestedContentOption.ON_ARRAY) && factory.supports(field)) {
				selfValidator = factory.create(field);
			}
			
			FieldSchema nestedField = new FieldSchema(
					field.getName(),
					subType,
					field.getProperties(),
					field.getConstraints());
			
			FieldDataValidator validator = FieldDataValidatorDispatcher.dispatch(nestedField, factory);
			
			if(validator == null && selfValidator == null) {
				return null;
			}else if(validator == null) {
				return selfValidator;
			}
			
			return new ArrayDataValidator(field.getName(), validator, selfValidator);
		}
		
		throw new IllegalArgumentException("The field must be array type");
	}
	
	@ToString
	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class ArrayDataValidator implements FieldDataValidator {

		@NonNull private String fieldName;
		@NonNull private FieldDataValidator validator;
		private FieldDataValidator selfValidator;
		
		@Override
		public ReactiveSingler<DataValidationResult> validate(ReactiveSingler<Object> singler) {
			SinglerContextBuilder builder = singler.getBuilder();
			
			return singler.flatMap(m -> validate(m, builder));
		}
		
		private ReactiveSingler<DataValidationResult> validate(Object value, SinglerContextBuilder builder) {
			ReactiveSingler<DataValidationResult> result = builder.build(DataValidationResult.ok());
			
			if(selfValidator != null) {
				ReactiveSingler<DataValidationResult> tempResult = result.flatMap(r -> {
					return selfValidator.validate(builder.build(value))
							.map(r::merge);
				});
				
				if(value instanceof SetterElement
					&& (value instanceof ArraySetterElement
						|| value instanceof SuperSetterElement
						|| value instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull())) {
					
					result = tempResult;
				}else {
					result = tempResult;
				}
			}
			
			if(value instanceof Collection<?> arrayValues) {
				AtomicInteger index = new AtomicInteger();
				
				for(Object item: arrayValues) {
					result = result.flatMap(res -> {
						if(!res.successful()) {
							return builder.build(res);
						}
						
						return validator.validate(builder.build(item))
								.map(nres -> res.merge(normalize(nres, index.incrementAndGet())));
					});
				}
				
				return result;
			}else if(value instanceof IndexSetterElement indexSetter) {
				result = result.flatMap(res -> {
					if(!res.successful()) {
						return builder.build(res);
					}
					
					return validator.validate(builder.build(indexSetter.getSubElement()))
							.map(nres -> res.merge(normalize(nres, indexSetter.getIndex())));
				});
			}else if(value instanceof AppendSetterElement appendSetter) {
				result = result.flatMap(res -> {
					if(!res.successful()) {
						return builder.build(res);
					}
					
					return validator.validate(builder.build(appendSetter.getSubElement()))
							.map(nres -> res.merge(normalize(nres, "+")));
				});
			}else if(value != null) {
				return builder.error(() -> new RuntimeException("The array value was expected"));
			}
			
			return result;
		}
		
		private DataValidationResult normalize(DataValidationResult result, Object indexOrAppend) {
			List<FieldDataValidationError> resultErrors = new ArrayList<>();
			
			for(FieldDataValidationError error: result.getErrors()) {
				String indexedFieldName = fieldName + "[" + indexOrAppend.toString() + "]";
				String subName = error.getName();							
				
				String errorName = (subName.startsWith(fieldName))
						? subName.replaceFirst(fieldName, indexedFieldName)
						: indexedFieldName;
				
				resultErrors.add(new FieldDataValidationError(errorName, error.getMessage()));
			}
			
			return (resultErrors.isEmpty()) 
					? DataValidationResult.ok()
					: DataValidationResult.fail(resultErrors);
		}
		
	}
	
}
