package com.lmlasmo.gioscito.core.content.compiler;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.FieldContentValidatorComposite;
import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.compiler.factory.inner.FieldContentInnerFactory;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

public class FieldContentValidatorResolver {

	private FieldContentValidatorFactoryRegistry registry;
		
	public FieldContentValidatorResolver(FieldContentValidatorFactoryRegistry registry) {
		if(registry == null) throw new NullPointerException("registry must be not null");
		
		if(!registry.isClosed()) throw new IllegalStateException("Registry must is closed");
		
		this.registry = registry;
	}
	
	public FieldContentValidatorComposite resolve(FieldScheme fieldScheme) {
		String name = fieldScheme.getName();
		Set<FieldPropertyContentValidator> propertyValidators = new LinkedHashSet<>();
		Set<FieldConstraintContentValidator> constraintValidators = new LinkedHashSet<>();
		
		for(PropertyContentValidatorFactory factory: registry.getProperties()) {
			FieldPropertyContentValidator validator = FieldContentInnerFactory.create(fieldScheme, factory);
			
			if(validator != null) propertyValidators.add(validator);
		}
		
		for(ConstraintContentValidatorFactory factory: registry.getConstraints()) {
			FieldConstraintContentValidator validator = FieldContentInnerFactory.create(fieldScheme, factory);
			
			if(validator != null) constraintValidators.add(validator);
		}
		
		return new FieldContentValidatorComposite(name, propertyValidators, constraintValidators);
	}
	
}
