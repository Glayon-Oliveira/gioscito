package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourcePropertyParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourcePropertyParserResult;
import com.lmlasmo.gioscito.core.schema.model.ResourceProperty;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ResourceComponentResolver {

	@NonNull private ResourceComponentParserRegistry registry;
	
	public ResourcePropertyParserResult<? extends ResourceProperty> resolveProperties(@NonNull String name, Object value) {
		List<ResourcePropertyParser> matcherParsers = new ArrayList<>();
		
		registry.getResources().stream()
			.filter(p -> p.matcher(name))
			.forEach(matcherParsers::add);
		
		if(matcherParsers.size() > 1) {
			Set<String> classNames = matcherParsers.stream()
					.map(Object::getClass)
					.map(c -> "%s.%s".formatted(c.getPackage(), c.getName()))
					.collect(Collectors.toSet());
			
			throw new RuntimeException(
					"There is more than one ResourcePropertyParser that matches %s: %s"
					.formatted(name,classNames)
					);
		}
		
		if(matcherParsers.isEmpty()) {
			throw new ParserNotFoundException("Resource '" + name + "' not found");
		}
		
		return matcherParsers.get(0).parse(value);
	}
	
}
