package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.data.validation.inner.FieldDataInnerValidatorFactory;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldDataValidatorResolver {

	@NonNull private DataValidatorFactoryRegistry registry;
	
	public FieldDataValidatorComposite resolve(FieldScheme fieldScheme) {
		Set<FieldDataValidator> validators = new LinkedHashSet<>();
		
		for(FieldDataValidatorFactory factory: registry.getFieldFactories()) {
			FieldDataValidator validator = FieldDataInnerValidatorFactory.create(fieldScheme, factory);
			
			if(validator != null) {
				validators.add(factory.create(fieldScheme));
			}
		}
		
		return new FieldDataValidatorComposite(fieldScheme.getName(), validators);
	}
	
}
