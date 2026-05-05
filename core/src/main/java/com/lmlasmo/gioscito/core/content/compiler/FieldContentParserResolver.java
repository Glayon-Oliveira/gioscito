package com.lmlasmo.gioscito.core.content.compiler;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldContentParserResolver {

	@NonNull private FieldContentParserFactoryRegistry registry;
	
	public FieldContentParser resolve(FieldSchema fieldSchema) {
		FieldContentParserFactory factory = registry.getFactories()
				.stream()
				.filter(f -> f.supports(fieldSchema))
				.findFirst()
				.orElseThrow(() -> new FactoryNotFoundException(
						"Factory not found to field " + fieldSchema.getName()
						));
		
		return factory.create(fieldSchema);
	}
	
}
