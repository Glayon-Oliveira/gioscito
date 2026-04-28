package com.lmlasmo.gioscito.core.content.compiler;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.FieldContentTransformerComposite;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

public class FieldContentTransformerResolver {
	
	private FieldContentTransformerFactoryRegistry registry;
		
	public FieldContentTransformerResolver(FieldContentTransformerFactoryRegistry registry) {
		if(registry == null) throw new NullPointerException("registry must be not null");
		
		if(!registry.isClosed()) throw new java.lang.IllegalStateException("Registry must be closed");
		
		this.registry = registry;
	}
	
	public FieldContentTransformerComposite resolve(FullScheme fullScheme, FieldScheme fieldScheme) {
		String name = fieldScheme.getName();
		Set<FieldPropertyContentTransformer> transformers = new LinkedHashSet<>();
		
		registry.getProperties().stream()
		.filter(f -> f.supports(fieldScheme))
		.map(f -> f.create(fullScheme, fieldScheme))
		.forEach(transformers::add);
		
		return new FieldContentTransformerComposite(name, transformers);
	}

}
