package com.lmlasmo.gioscito.core.content.compiler.factory;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class AttributeContentFactoryRegistry extends CloseableRegistry {

	private LinkedHashSet<AttributeContentValidatorFactory> originalValidatorFactories = new LinkedHashSet<>();
	private LinkedHashSet<AttributeContentTransformerFactory> originalTransformerFactories = new LinkedHashSet<>();
	
	@Getter
	private Set<AttributeContentValidatorFactory> validatorFactories = Collections.unmodifiableSet(originalValidatorFactories);
	
	@Getter
	private Set<AttributeContentTransformerFactory> transformerFactories = Collections.unmodifiableSet(originalTransformerFactories);
	
	public AttributeContentFactoryRegistry addValidator(AttributeContentValidatorFactory factory) {
		super.add(factory, originalValidatorFactories);
		return this;
	}
	
	public AttributeContentFactoryRegistry addTransformer(AttributeContentTransformerFactory factory) {
		super.add(factory, originalTransformerFactories);
		return this;
	}
	
}
