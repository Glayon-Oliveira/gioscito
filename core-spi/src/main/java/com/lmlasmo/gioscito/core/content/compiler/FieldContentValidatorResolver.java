package com.lmlasmo.gioscito.core.content.compiler;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.FieldContentValidatorComposite;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

public class FieldContentValidatorResolver {

	private FieldContentValidatorFactoryRegistry registry;
		
	public FieldContentValidatorResolver(FieldContentValidatorFactoryRegistry registry) {
		if(registry == null) throw new NullPointerException("registry must be not null");
		
		if(!registry.isClosed()) throw new IllegalStateException("Registry must is closed");
		
		this.registry = registry;
	}
	
	public FieldContentValidatorComposite resolve(FullScheme fullScheme, FieldScheme fieldScheme) {
		String name = fieldScheme.getName();
		Set<FieldPropertyContentValidator> propertyValidators = new LinkedHashSet<>();
		Set<FieldConstraintContentValidator> constraintValidators = new LinkedHashSet<>();
	
		registry.getProperties().stream()
		.filter(f -> f.supports(fieldScheme))
		.map(f -> f.create(fullScheme, fieldScheme))
		.forEach(propertyValidators::add);
		
		registry.getConstraints().stream()
		.filter(f -> f.supports(fieldScheme))
		.map(f -> f.create(fullScheme, fieldScheme))
		.forEach(constraintValidators::add);
		
		return new FieldContentValidatorComposite(name, propertyValidators, constraintValidators);
	}
	
}
