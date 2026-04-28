package com.lmlasmo.gioscito.core.content.compiler.factory;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class FieldContentTransformerFactoryRegistry extends CloseableRegistry {

	private LinkedHashSet<PropertyContentTransformerFactory> originalProperties = new LinkedHashSet<>();
	
	@Getter
	private Set<PropertyContentTransformerFactory> properties = Collections.unmodifiableSet(originalProperties);
	
	public FieldContentTransformerFactoryRegistry addProperty(PropertyContentTransformerFactory factory) {
		super.add(factory, originalProperties);
		return this;
	}
	
	public FieldContentTransformerFactoryRegistry addPropertyBefore(PropertyContentTransformerFactory factory, Class<? extends PropertyContentTransformerFactory> target) {
		super.addBefore(factory, target, originalProperties);
		return this;
	}
	
	public FieldContentTransformerFactoryRegistry addPropertyAfter(PropertyContentTransformerFactory factory, Class<? extends PropertyContentTransformerFactory> target) {
		super.addAfter(factory, target, originalProperties);
		return this;
	}
	
	public FieldContentTransformerFactoryRegistry removeProperty(Class<PropertyContentTransformerFactory> clazz) {
		super.remove(clazz, originalProperties);
		return this;
	}
	
}
