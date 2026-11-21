package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.FieldProperty;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldPropertyParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldPropertyParserResult;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldPropertyResolver {

	@NonNull private FieldParserRegistry registry;
	@NonNull private DefaultPropertyParser defaultPropertyParser;
	
	public FieldPropertyParserResult<? extends FieldProperty> resolve(@NonNull FieldType type, 
			@NonNull String key, Object value) {
		
		List<FieldPropertyParser> parsers = new ArrayList<>();
		
		if(defaultPropertyParser.matcher(key)) {
			tryAddParser(key, type, defaultPropertyParser, parsers);
		}
		
		for(FieldPropertyParser element: registry.getProperties()) {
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
					"Invalid property", 
					"Property " + key + " cannot be resolved"
					);
			
			return new FieldPropertyParserResult<>(error);
		}
		
		return parsers.get(0).parse(value);
	}
	
	private void tryAddParser(String key, FieldType type, FieldPropertyParser parser, List<FieldPropertyParser> parsers) {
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
