package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class AttributeContentFactoryRegistry extends CloseableRegistry {

	public Set<AttributeContentValidatorFactory> getValidatorFactories() {
		return super.get(AttributeContentValidatorFactory.class);
	}
	
	public Set<AttributeContentTransformerFactory> getTransformerFactories() {
		return super.get(AttributeContentTransformerFactory.class);
	}
	
	public AttributeContentFactoryRegistry addValidator(AttributeContentValidatorFactory factory) {
		super.add(factory, AttributeContentValidatorFactory.class);
		return this;
	}
	
	public AttributeContentFactoryRegistry addTransformer(AttributeContentTransformerFactory factory) {
		super.add(factory, AttributeContentTransformerFactory.class);
		return this;
	}
	
}
