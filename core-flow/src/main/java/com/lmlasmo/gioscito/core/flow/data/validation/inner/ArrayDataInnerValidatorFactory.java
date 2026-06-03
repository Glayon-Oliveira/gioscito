package com.lmlasmo.gioscito.core.flow.data.validation.inner;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import com.lmlasmo.gioscito.core.content.compiler.factory.ContentInnerSupport.ContentInnerOption;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidationResult;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidationError;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidator;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidatorFactory;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArrayDataInnerValidatorFactory {

	public static FieldDataValidator create(FieldScheme field, FieldDataValidatorFactory factory) {
		if(field.getType() instanceof ArrayType arrayType) {
			FieldType subType = arrayType.getSubType();
			
			FieldDataValidator selfValidator = null;
			
			if(factory.containsOption(ContentInnerOption.ON_ARRAY) && factory.supports(field)) {
				selfValidator = factory.create(field);
			}
			
			FieldScheme innerField = new FieldScheme(
					field.getName(),
					subType,
					field.getProperties(),
					field.getConstraints());
			
			FieldDataValidator validator = FieldDataInnerValidatorFactory.create(innerField, factory);
			
			if(validator == null && selfValidator == null) {
				return null;
			}else if(validator == null) {
				return selfValidator;
			}
			
			return new ArrayDataInnerValidator(field.getName(), validator, selfValidator);
		}
		
		throw new IllegalArgumentException("The field must be array type");
	}
	
	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class ArrayDataInnerValidator implements FieldDataValidator {

		@NonNull private String fieldName;
		@NonNull private FieldDataValidator validator;
		private FieldDataValidator selfValidator;
		
		@Override
		public ReactiveSingler<DataValidationResult> validate(ReactiveSingler<Object> singler) {
			SinglerContextBuilder builder = singler.getBuilder();
			
			return singler.flatMap(m -> {
				ReactiveSingler<DataValidationResult> result = builder.build(DataValidationResult.ok());
				
				if(selfValidator != null) {
					result = result.flatMap(r -> {
						return selfValidator.validate(builder.build(m))
								.map(r::merge);
					});
				}
				
				if(m instanceof Collection<?> arrayValues) {
					AtomicInteger index = new AtomicInteger();
					
					for(Object item: arrayValues) {
						result = result.flatMap(res -> {
							if(!res.successful()) {
								return builder.build(res);
							}
							
							return validator.validate(builder.build(item))
									.map(inner -> res.merge(normalize(inner, index.incrementAndGet())));
						});
					}
					
					return result;
				}else if(m != null) {
					return builder.error(() -> new RuntimeException("The array value was expected"));
				}
				
				return result;
			});
		}
		
		private DataValidationResult normalize(DataValidationResult result, int index) {
			List<FieldDataValidationError> resultErrors = new ArrayList<>();
			
			for(FieldDataValidationError error: result.getErrors()) {
				String indexedFieldName = fieldName + "[" + index + "]";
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
