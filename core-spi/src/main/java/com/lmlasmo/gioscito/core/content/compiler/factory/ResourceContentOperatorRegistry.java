package com.lmlasmo.gioscito.core.content.compiler.factory;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.ServiceLoader;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.registration.ResourceContentRegistration;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class ResourceContentOperatorRegistry extends CloseableRegistry {
	
	private LinkedHashSet<ResourceContentValidatorFactory> originalValidators = new LinkedHashSet<>();
	private LinkedHashSet<ResourceContentTransformerFactory> originalTransformers = new LinkedHashSet<>(); 

	@Getter
	private Set<ResourceContentValidatorFactory> validators = Collections.unmodifiableSet(originalValidators);
	
	@Getter
	private Set<ResourceContentTransformerFactory> transformers = Collections.unmodifiableSet(originalTransformers);
	
	public ResourceContentOperatorRegistry withDefault() {
		ServiceLoader.load(ResourceContentRegistration.class)
		.forEach(r -> r.register(this));
		
		return this;
	}
	
	public ResourceContentOperatorRegistry addValidator(ResourceContentValidatorFactory factory) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		super.add(factory, originalValidators);
		return this;
	}
	
	public ResourceContentOperatorRegistry addValidatorBefore(ResourceContentValidatorFactory factory, Class<ResourceContentValidatorFactory> target) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		super.addBefore(factory, target, originalValidators);
		return this;
	}
	
	public ResourceContentOperatorRegistry addValidatorAfter(ResourceContentValidatorFactory factory,
			Class<ResourceContentValidatorFactory> target) {
		
		super.addAfter(factory, target, originalValidators);
		return this;
	}
	
	public ResourceContentOperatorRegistry addTransformer(ResourceContentTransformerFactory factory) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		super.add(factory, this.originalTransformers);
		return this;
	}
	
	public ResourceContentOperatorRegistry addTransformerBefore(ResourceContentTransformerFactory factory, 
			Class<ResourceContentTransformerFactory> target) {
		
		super.addBefore(factory, target, originalTransformers);
		return this;
	}
	
	public ResourceContentOperatorRegistry addTransformerAfter(ResourceContentTransformerFactory factory, 
			Class<ResourceContentTransformerFactory> target) {
		
		super.addAfter(factory, target, originalTransformers);
		return this;
	}
	
	public ResourceContentOperatorRegistry removeValidator(Class<ResourceContentValidatorFactory> clazz) {
		super.remove(clazz, originalValidators);
		return this;
	}
	
	public ResourceContentOperatorRegistry removeTransformer(Class<ResourceContentTransformerFactory> clazz) {
		super.remove(clazz, originalTransformers);
		return this;
	}
	
}
