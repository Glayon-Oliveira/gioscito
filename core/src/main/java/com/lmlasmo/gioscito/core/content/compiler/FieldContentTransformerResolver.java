package com.lmlasmo.gioscito.core.content.compiler;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.FieldContentTransformerComposite;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentTransformerFactory;
import com.lmlasmo.gioscito.core.content.compiler.factory.inner.FieldContentInnerFactory;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldContentTransformerResolver {
	
	@NonNull private FieldContentTransformerFactoryRegistry registry;
		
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
