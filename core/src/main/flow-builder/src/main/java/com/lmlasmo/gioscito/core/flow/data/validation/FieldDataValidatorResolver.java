package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.schema.FieldSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldDataValidatorResolver {

	@NonNull private DataValidatorFactoryRegistry registry;
	
	public FieldDataValidatorResolver(@NonNull GioscitoContext context) {
		this.registry = context.getDataValidatorFactoryRegistry();
	}
	
	public FieldDataValidatorComposite resolve(FieldSchema fieldSchema) {
		Set<FieldDataValidator> validators = new LinkedHashSet<>();
		
		for(FieldDataValidatorFactory factory: registry.getFieldFactories()) {
			FieldDataValidator validator = FieldDataValidatorDispatcher.dispatch(fieldSchema, factory);
			
			if(validator != null) {
				validators.add(validator);
			}
		}
		
		return new FieldDataValidatorComposite(fieldSchema.getName(), validators);
	}
	
}
