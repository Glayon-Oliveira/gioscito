package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldSchemaParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.StructSchemaParserResult;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class StructSchemaAssembler {

	@NonNull private FieldSchemaAssembler fieldResolver;
	
	public StructSchemaAssembler(@NonNull GioscitoContext context) {
		this(new FieldSchemaAssembler(context));
	}
	
	public StructSchemaParserResult assemble(@NonNull String name, @NonNull Map<String, Object> structMap) {
		if(!name.matches(FullSchemaAssembler.COMPONENT_NAMING_REGEX)) {
			throw new RuntimeException("Struct name must contain at least one letter and only letters, numbers, '_' and '-' are allowed");
		}
		
		Set<FieldSchemaParserResult> fields = new LinkedHashSet<>();
		
		try {
			structMap.forEach((k,v) -> {
				FieldSchemaParserResult field = fieldResolver.assemble(k, v);
				
				fields.add(field);
			});
		}catch(Exception e) {
			throw new RuntimeException("Struct " + name + " cannot be resolved", e);
		}
		
		return new StructSchemaParserResult(name, fields);
	}
	
}
