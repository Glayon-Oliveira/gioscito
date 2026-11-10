package com.lmlasmo.gioscito.core.flow.content.compiler;

import java.util.Set;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.FieldSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldContentParserResolver {

	@NonNull private FieldContentParserFactoryRegistry registry;
	
	public FieldContentParserResolver(@NonNull GioscitoContext context) {
		this(context.getFieldContentParserFactoryRegistry());
	}
	
	public FieldContentParser resolve(FieldSchema fieldSchema) {		
		return FieldContentDispatcher.dispatch(fieldSchema, resolve());
	}
	
	public Function<FieldSchema, FieldContentParser> resolve() {
		Set<FieldContentParserFactory> factories = registry.getFactories();
		
		return field -> {
			FieldContentParserFactory factory = factories.stream()
					.filter(f -> f.supports(field))
					.findFirst()
					.orElseThrow(() -> new FactoryNotFoundException(
							"Factory not found to field " + field.getName()
							));
			
			return factory.create(field);
		};
	}
	
}
