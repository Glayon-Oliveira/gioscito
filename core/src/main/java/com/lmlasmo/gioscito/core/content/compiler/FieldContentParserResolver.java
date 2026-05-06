package com.lmlasmo.gioscito.core.content.compiler;

import java.util.Set;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.inner.FieldContentInnerParserFactory;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldContentParserResolver {

	@NonNull private FieldContentParserFactoryRegistry registry;
	
	public FieldContentParser resolve(FieldScheme fieldScheme) {		
		return FieldContentInnerParserFactory.create(fieldScheme, resolve());
	}
	
	public Function<FieldScheme, FieldContentParser> resolve() {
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
