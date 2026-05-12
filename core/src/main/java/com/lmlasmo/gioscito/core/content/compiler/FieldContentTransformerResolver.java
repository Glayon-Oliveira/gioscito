package com.lmlasmo.gioscito.core.content.compiler;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.FieldContentTransformerComposite;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentTransformerFactory;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldContentTransformerResolver {
	
	@NonNull private FieldContentTransformerFactoryRegistry registry;
		
	public FieldContentTransformerComposite resolve(FieldSchema fieldSchema) {
		String name = fieldSchema.getName();
		Set<FieldPropertyContentTransformer> transformers = new LinkedHashSet<>();
		
		for(PropertyContentTransformerFactory factory: registry.getProperties()) {
			FieldPropertyContentTransformer transformer = FieldContentDispatcher.dispatch(fieldSchema, factory);
			
			if(transformer != null) transformers.add(transformer);
		}
		
		return new FieldContentTransformerComposite(name, transformers);
	}

}
