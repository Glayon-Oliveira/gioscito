package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldSchemaParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.StructSchemaParserResult;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class StructSchemaAssembler {

	@NonNull private FieldSchemaAssembler fieldResolver;
	
	public StructSchemaParserResult assemble(@NonNull String name, @NonNull Map<String, Object> structMap) {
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
