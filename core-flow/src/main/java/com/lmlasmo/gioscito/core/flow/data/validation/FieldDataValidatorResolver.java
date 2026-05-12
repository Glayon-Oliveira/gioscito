package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.model.FieldSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldDataValidatorResolver {

	@NonNull private DataValidatorFactoryRegistry registry;
	
	public FieldDataValidatorComposite resolve(FieldSchema fieldSchema) {
		Set<FieldDataValidator> validators = new LinkedHashSet<>();
		
		for(FieldDataValidatorFactory factory: registry.getFieldFactories()) {
			FieldDataValidator validator = FieldDataValidatorDispatcher.dispatch(fieldSchema, factory);
			
			if(validator != null) {
				validators.add(factory.create(fieldSchema));
			}
		}
		
		return new FieldDataValidatorComposite(fieldSchema.getName(), validators);
	}
	
}
