package com.lmlasmo.gioscito.core.flow.data.validation.inner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidationResult;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidationError;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidator;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidatorFactory;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StructDataInnerValidatorFactory {

	public static FieldDataValidator create(FieldScheme field, FieldDataValidatorFactory factory) {
		if(field.getType() instanceof StructType structType) {
			StructScheme structScheme = structType.getStructScheme();
			
			Map<String, FieldDataValidator> innerValidators = new HashMap<>();
			
			for(FieldScheme f: structScheme.getFields()) {
				FieldDataValidator validator = FieldDataInnerValidatorFactory.create(f, factory);
				
				if(validator == null) continue;
				
				innerValidators.put(f.getName(), validator);
			}
			
			return new StructDataInnerValidator(field.getName(), innerValidators);
		}
		
		throw new IllegalArgumentException("The field must be struct type");
	}
	
	@RequiredArgsConstructor
	public static class StructDataInnerValidator implements FieldDataValidator {

		@NonNull private String fieldName;
		@NonNull private Map<String, FieldDataValidator> validators;
		
		@SuppressWarnings("unchecked")
		@Override
		public ReactiveSingler<DataValidationResult> validate(ReactiveSingler<Object> singler) {
			SinglerContextBuilder builder = singler.getBuilder();
			
			return singler.flatMap(m -> {
				if(m instanceof Content content) {
					return validate(content.toMap(), builder);
				}else if(m instanceof Map<?,?> map) {
					return validate((Map<String, Object>) map, builder);
				}
				
				return builder.build(DataValidationResult.ok());
			});
		}
		
		public ReactiveSingler<DataValidationResult> validate(Map<String, Object> value, SinglerContextBuilder builder) {
			ReactiveSingler<DataValidationResult> result = builder.build(DataValidationResult.ok());
			
			for(Entry<String, Object> ey: value.entrySet()) {
				FieldDataValidator validator = validators.get(ey.getKey());
				
				if(validator == null) continue;
				
				result = result.flatMap(res -> {
					if(!res.successful()) {
						return builder.build(res);
					}
					
					return validator.validate(builder.build(ey.getValue()))
							.map(this::normalize);
				});
			}
			
			return result;
		}
		
		private DataValidationResult normalize(DataValidationResult result) {
			List<FieldDataValidationError> resultErrors = new ArrayList<>();
			
			for(FieldDataValidationError error: result.getErrors()) {
				String name = String.join(".", fieldName, error.getName());
				
				resultErrors.add(new FieldDataValidationError(name, error.getMessage()));
			}
			
			return (resultErrors.isEmpty()) 
					? DataValidationResult.ok()
					: DataValidationResult.fail(resultErrors);
		}
	}	
	
}
