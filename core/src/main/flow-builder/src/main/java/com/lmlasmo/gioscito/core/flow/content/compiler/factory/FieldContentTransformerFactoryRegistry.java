package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class FieldContentTransformerFactoryRegistry extends CloseableRegistry {

	public Set<PropertyContentTransformerFactory> getProperties() {
		return super.get(PropertyContentTransformerFactory.class);
	}
	
	public FieldContentTransformerFactoryRegistry addProperty(PropertyContentTransformerFactory factory) {
		super.add(factory, PropertyContentTransformerFactory.class);
		return this;
	}
	
	public FieldContentTransformerFactoryRegistry addPropertyBefore(PropertyContentTransformerFactory factory, Class<? extends PropertyContentTransformerFactory> target) {
		super.addBefore(factory, target, PropertyContentTransformerFactory.class);
		return this;
	}
	
	public FieldContentTransformerFactoryRegistry addPropertyAfter(PropertyContentTransformerFactory factory, Class<? extends PropertyContentTransformerFactory> target) {
		super.addAfter(factory, target, PropertyContentTransformerFactory.class);
		return this;
	}
	
	public FieldContentTransformerFactoryRegistry removeProperty(Class<PropertyContentTransformerFactory> clazz) {
		super.remove(clazz, PropertyContentTransformerFactory.class);
		return this;
	}
	
}
