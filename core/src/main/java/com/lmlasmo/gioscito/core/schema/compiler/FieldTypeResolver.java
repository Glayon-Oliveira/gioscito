package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.schema.compiler.parser.ArrayTypeParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.StructReferenceTypeParser;
import com.lmlasmo.gioscito.core.schema.model.FieldType;

import lombok.NonNull;

public class FieldTypeResolver {

	private FieldParserRegistry registry;
	private ArrayTypeParser arrayParser;
	
	private StructReferenceTypeParser structReferenceParser = new StructReferenceTypeParser();
	
	public FieldTypeResolver(@NonNull FieldParserRegistry registry) {
		this.registry = registry;
		this.arrayParser = new ArrayTypeParser(registry);
	}
	
	public FieldTypeParserResult<? extends FieldType> resolve(@NonNull Object type) {
		List<FieldTypeParser> parsers = new ArrayList<>();
		
		if(arrayParser.matcher(type.toString())) {
			return arrayParser.parse(type);
		}else if(structReferenceParser.matcher(type.toString())) {
			return structReferenceParser.parse(type);
		}
		
		for(FieldTypeParser element: registry.getTypes()) {
			if(element.matcher(type.toString())) {
				parsers.add(element);
			}
		}
		
		if(parsers.size() > 1) {
			Set<String> classNames = parsers.stream()
					.map(Object::getClass)
					.map(c -> "%s.%s".formatted(c.getPackage(), c.getName()))
					.collect(Collectors.toSet());
			
			throw new AmbiguousParserException(
					"There is more than one FieldTypeParser that matches %s: %s"
					.formatted(type,classNames)
					);
		}
		
		if(parsers.isEmpty()) {
			ComponentParserError error = new ComponentParserError(
					"Invalid type", 
					"Type '" + type + "' not found"
					);
			
			return new FieldTypeParserResult<>(error);
		}
		
		return parsers.get(0).parse(type);
	}
	
}
