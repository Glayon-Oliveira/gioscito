package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import com.lmlasmo.gioscito.core.content.compiler.factory.NestedContentSupport.NestedContentOption;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;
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
									.map(nres -> res.merge(normalize(nres, index.incrementAndGet())));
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
