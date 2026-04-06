package com.lmlasmo.gioscito.core.scheme.compiler;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldPropertyResolver {

	@NonNull private FieldParserRegistry registry;
	
	public FieldPropertyParserResult<? extends FieldProperty> resolve(@NonNull FieldType type, 
			@NonNull String key, Object value) {
		
		List<FieldPropertyParser> parsers = new ArrayList<>();
		
		for(FieldPropertyParser element: registry.getProperties()) {
			if(element.matcher(key) && element.supports(type)) {
				parsers.add(element);
			}
		}
		
		if(parsers.size() > 1) {
			Set<String> classNames = parsers.stream()
					.map(Object::getClass)
					.map(c -> "%s.%s".formatted(c.getPackage(), c.getName()))
					.collect(Collectors.toSet());
			
			throw new AmbiguousParserException(
					"There is more than one FieldPropertyParser that matches %s: %s"
					.formatted(key, classNames)
					);
		}
		
		if(parsers.isEmpty()) {
			ComponentParserError error = new ComponentParserError(
					"Invalid property", 
					"Property " + value + " cannot be resolved"
					);
			
			return new FieldPropertyParserResult<>(error);
		}
		
		return parsers.get(0).parse(value);
	}
	
}
