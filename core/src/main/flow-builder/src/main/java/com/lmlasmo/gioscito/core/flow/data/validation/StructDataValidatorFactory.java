package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.content.Content;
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
public final class StructDataValidatorFactory {

	public static FieldDataValidator create(FieldSchema field, FieldDataValidatorFactory factory) {
		if(field.getType() instanceof StructType structType) {
			StructSchema structSchema = structType.getStructSchema();
			
			FieldDataValidator selfValidator = null;
			
			if(factory.containsOption(NestedContentOption.ON_STRUCT) && factory.supports(field)) {
				selfValidator = factory.create(field);
			}
			
			Map<String, FieldDataValidator> validators = new HashMap<>();
			
			for(FieldSchema f: structSchema.getFields()) {
				FieldDataValidator validator = FieldDataValidatorDispatcher.dispatch(f, factory);
				
				if(validator == null) continue;
				
				validators.put(f.getName(), validator);
			}
			
			return new StructDataValidator(field.getName(), validators, selfValidator);
		}
		
		throw new IllegalArgumentException("The field must be struct type");
	}
	
	@ToString
	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class StructDataValidator implements FieldDataValidator {

		@NonNull private String fieldName;
		@NonNull private Map<String, FieldDataValidator> validators;
		private FieldDataValidator selfValidator;
		
		@SuppressWarnings("unchecked")
		@Override
		public ReactiveSingler<DataValidationResult> validate(ReactiveSingler<Object> singler) {
			SinglerContextBuilder builder = singler.getBuilder();
			
			return singler.flatMap(m -> {
				ReactiveSingler<DataValidationResult> result = builder.build(DataValidationResult.ok());
				
				if(selfValidator != null) {
					ReactiveSingler<DataValidationResult> tempResult = result.flatMap(r -> {
						return selfValidator.validate(builder.build(m))
								.map(r::merge);
					});
					
					if(m instanceof SetterElement) {
						if((m instanceof MapSetterElement
							|| m instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull())) {
							
							result = tempResult;
						}
					}else {
						result = tempResult;
					}
				}
				
				Map<String, Object> mapContent = (m instanceof Content content) 
						? content.toMap() 
						: (m instanceof Map<?,?> map) 
							? (Map<String, Object>) map
							: null;
				
				if(mapContent != null) {
					result = result.flatMap(r -> {
						 return validate(mapContent, builder)
								 .map(r::merge);
					});
				}
				
				return result;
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
