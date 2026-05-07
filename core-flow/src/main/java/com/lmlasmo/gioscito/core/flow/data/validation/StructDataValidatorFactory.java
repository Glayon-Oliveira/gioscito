package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StructDataValidatorFactory {

	public static FieldDataValidator create(FieldSchema field, FieldDataValidatorFactory factory) {
		if(field.getType() instanceof StructType structType) {
			StructSchema structSchema = structType.getStructSchema();
			
			Map<String, FieldDataValidator> validators = new HashMap<>();
			
			for(FieldSchema f: structSchema.getFields()) {
				FieldDataValidator validator = FieldDataValidatorDispatcher.dispatch(f, factory);
				
				if(validator == null) continue;
				
				validators.put(f.getName(), validator);
			}
			
			return new StructDataValidator(field.getName(), validators);
		}
		
		throw new IllegalArgumentException("The field must be struct type");
	}
	
	@RequiredArgsConstructor
	public static class StructDataValidator implements FieldDataValidator {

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
