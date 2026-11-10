package com.lmlasmo.gioscito.core.flow.content.compiler;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.FieldContentTransformerComposite;
import com.lmlasmo.gioscito.core.flow.content.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.PropertyContentTransformerFactory;
import com.lmlasmo.gioscito.core.schema.FieldSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldContentTransformerResolver {
	
	@NonNull private FieldContentTransformerFactoryRegistry registry;
	
	public FieldContentTransformerResolver(@NonNull GioscitoContext context) {
		this(context.getFieldContentTransformerFactoryRegistry());
	}
		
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
