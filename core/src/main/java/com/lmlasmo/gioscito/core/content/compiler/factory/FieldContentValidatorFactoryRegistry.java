package com.lmlasmo.gioscito.core.content.compiler.factory;

import java.util.ServiceLoader;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.registration.FieldContentValidatorRegistration;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class FieldContentValidatorFactoryRegistry extends CloseableRegistry {
	
	public Set<PropertyContentValidatorFactory> getProperties() {
		return super.get(PropertyContentValidatorFactory.class);
	}
	
	public Set<ConstraintContentValidatorFactory> getConstraints() {
		return super.get(ConstraintContentValidatorFactory.class);
	}
	
	public FieldContentValidatorFactoryRegistry withDefault() {
		ServiceLoader.load(FieldContentValidatorRegistration.class)
		.forEach(r -> r.register(this));
		
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry addProperty(PropertyContentValidatorFactory factory) {
		super.add(factory, PropertyContentValidatorFactory.class);
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry addPropertyBefore(PropertyContentValidatorFactory factory,
			Class<PropertyContentValidatorFactory> target) {
		
		super.addBefore(factory, target, PropertyContentValidatorFactory.class);	
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry addPropertyAfter(PropertyContentValidatorFactory factory,
			Class<PropertyContentValidatorFactory> target) {
		
		super.addAfter(factory, target, PropertyContentValidatorFactory.class);
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry addConstraint(ConstraintContentValidatorFactory factory) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		super.add(factory, ConstraintContentValidatorFactory.class);
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry addConstraintBefore(ConstraintContentValidatorFactory factory,
			Class<ConstraintContentValidatorFactory> target) {
		
		super.addBefore(factory, target, ConstraintContentValidatorFactory.class);
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry addConstraintAfter(ConstraintContentValidatorFactory factory,
			Class<ConstraintContentValidatorFactory> target) {
		
		super.addAfter(factory, target, ConstraintContentValidatorFactory.class);
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry removeProperty(Class<PropertyContentValidatorFactory> clazz) {
		super.remove(clazz, PropertyContentValidatorFactory.class);
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry removeConstraint(Class<ConstraintContentValidatorFactory> clazz) {
		super.remove(clazz, ConstraintContentValidatorFactory.class);
		return this;
	}

}
