package com.lmlasmo.gioscito.core.scheme.compiler;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldConstraintResolver {

	@NonNull private FieldParserRegistry registry;
	
	public FieldConstraintParserResult<? extends FieldConstraint> resolve(@NonNull FieldType type,
			@NonNull String key, Object value) {
		List<FieldConstraintParser> parsers = new ArrayList<>();
		
		for(FieldConstraintParser element: registry.getConstraints()) {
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
					"Invalid constrait", 
					"Constraint " + value + " cannot be resolved"
					);
			
			return new FieldConstraintParserResult<>(error);
		}
			
		return parsers.get(0).parse(value);
	}
	
}
