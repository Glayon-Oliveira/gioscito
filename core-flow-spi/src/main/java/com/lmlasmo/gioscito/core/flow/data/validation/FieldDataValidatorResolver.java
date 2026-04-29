package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

import lombok.NonNull;

public class FieldDataValidatorResolver {

	private DataValidatorFactoryRegistry registry;
	
	public FieldDataValidatorResolver(@NonNull DataValidatorFactoryRegistry registry) {
		if(!registry.isClosed()) throw new IllegalStateException("DataValidatorFactoryRegistry must be closed");
		
		this.registry = registry;
	}
	
	public FieldDataValidatorComposite resolve(FieldScheme fieldScheme) {
		Set<FieldDataValidator> validators = new LinkedHashSet<>();
		
		for(FieldDataValidatorFactory factory: registry.getFieldFactories()) {
			if(factory.supports(fieldScheme)) {
				validators.add(factory.create(fieldScheme));
			}
		}
		
		return new FieldDataValidatorComposite(fieldScheme.getName(), validators);
	}
	
}
