package com.lmlasmo.gioscito.core.content.compiler;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.FieldContentTransformerComposite;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentTransformerFactory;
import com.lmlasmo.gioscito.core.content.compiler.factory.inner.FieldContentInnerFactory;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

public class FieldContentTransformerResolver {
	
	private FieldContentTransformerFactoryRegistry registry;
		
	public FieldContentTransformerResolver(FieldContentTransformerFactoryRegistry registry) {
		if(registry == null) throw new NullPointerException("registry must be not null");
		
		if(!registry.isClosed()) throw new java.lang.IllegalStateException("Registry must be closed");
		
		this.registry = registry;
	}
	
	public FieldContentTransformerComposite resolve( FieldScheme fieldScheme) {
		String name = fieldScheme.getName();
		Set<FieldPropertyContentTransformer> transformers = new LinkedHashSet<>();
		
		for(PropertyContentTransformerFactory factory: registry.getProperties()) {
			FieldPropertyContentTransformer transformer = FieldContentInnerFactory.create(fieldScheme, factory);
			
			if(transformer != null) transformers.add(transformer);
		}
		
		return new FieldContentTransformerComposite(name, transformers);
	}

}
