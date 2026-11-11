package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.schema.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.NullableConstraintParser;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.FieldType;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldConstraintResolver {

	@NonNull private FieldParserRegistry registry;
	
	public FieldConstraintParserResult<? extends FieldConstraint> resolve(@NonNull FieldType type,
			@NonNull String key, Object value) {
		List<FieldConstraintParser> parsers = new ArrayList<>();
		
		tryAddParser(key, type, new NullableConstraintParser(), parsers);
		
		for(FieldConstraintParser element: registry.getConstraints()) {
			tryAddParser(key, type, element, parsers);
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
					"Invalid constraint", 
					"Constraint " + key + " cannot be resolved"
					);
			
			return new FieldConstraintParserResult<>(error);
		}
			
		return parsers.get(0).parse(value);
	}
	
	private void tryAddParser(String key, FieldType type, FieldConstraintParser parser, List<FieldConstraintParser> parsers) {
		if(parser.matcher(key)) {
			if(type instanceof ArrayType arrayType) {
				if(!parser.rejectedTypes().contains(ArrayType.class)) {
					tryAddParser(key, arrayType.getSubType(), parser, parsers);
				}
				
				if(!parsers.contains(parser) && parser.supports(arrayType)) {
					parsers.add(parser);
				}
			}else if(parser.supports(type)) {
				parsers.add(parser);
			}
		}
	}
	
}
