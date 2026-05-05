package com.lmlasmo.gioscito.core.content.compiler.factory;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.ServiceLoader;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.registration.FieldContentValidatorRegistration;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class FieldContentValidatorFactoryRegistry extends CloseableRegistry {
	
	private LinkedHashSet<PropertyContentValidatorFactory> originalProperties = new LinkedHashSet<>();
	private LinkedHashSet<ConstraintContentValidatorFactory> originalConstraints = new LinkedHashSet<>();
	
	@Getter
	private Set<PropertyContentValidatorFactory> properties = Collections.unmodifiableSet(originalProperties);
	
	@Getter
	private Set<ConstraintContentValidatorFactory> constraints = Collections.unmodifiableSet(originalConstraints);
	
	public FieldContentValidatorFactoryRegistry withDefault() {
		ServiceLoader.load(FieldContentValidatorRegistration.class)
		.forEach(r -> r.register(this));
		
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry addProperty(PropertyContentValidatorFactory factory) {
		super.add(factory, originalProperties);
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry addPropertyBefore(PropertyContentValidatorFactory factory,
			Class<PropertyContentValidatorFactory> target) {
		
		super.addBefore(factory, target, originalProperties);	
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry addPropertyAfter(PropertyContentValidatorFactory factory,
			Class<PropertyContentValidatorFactory> target) {
		
		super.addAfter(factory, target, originalProperties);
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry addConstraint(ConstraintContentValidatorFactory factory) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		super.add(factory, originalConstraints);
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry addConstraintBefore(ConstraintContentValidatorFactory factory,
			Class<ConstraintContentValidatorFactory> target) {
		
		super.addBefore(factory, target, originalConstraints);
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry addConstraintAfter(ConstraintContentValidatorFactory factory,
			Class<ConstraintContentValidatorFactory> target) {
		
		super.addAfter(factory, target, originalConstraints);
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry removeProperty(Class<PropertyContentValidatorFactory> clazz) {
		super.remove(clazz, originalProperties);
		return this;
	}
	
	public FieldContentValidatorFactoryRegistry removeConstraint(Class<ConstraintContentValidatorFactory> clazz) {
		super.remove(clazz, originalConstraints);
		return this;
	}

}
