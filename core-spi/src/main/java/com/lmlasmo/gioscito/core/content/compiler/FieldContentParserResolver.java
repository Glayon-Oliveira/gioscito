package com.lmlasmo.gioscito.core.content.compiler;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactory;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldContentParserResolver {

	@NonNull private FieldContentParserFactoryRegistry registry;
	
	public FieldContentParser resolve(FullScheme fullScheme, FieldScheme fieldScheme) {
		FieldContentParserFactory factory = registry.getFactories()
				.stream()
				.filter(f -> f.supports(fieldScheme))
				.findFirst()
				.orElseThrow(() -> new FactoryNotFoundException(
						"Factory not found to field " + fieldScheme.getName()
						));
		
		return factory.create(fullScheme, fieldScheme);
	}
	
}
