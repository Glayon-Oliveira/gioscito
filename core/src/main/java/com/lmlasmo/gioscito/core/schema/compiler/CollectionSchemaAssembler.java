package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.CollectionSchemaParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldSchemaParserResult;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionSchemaAssembler {

	@NonNull private FieldSchemaAssembler fieldResolver;
	
	public CollectionSchemaParserResult assemble(@NonNull String name, @NonNull Map<String, Object> collectionMap) {
		Set<FieldSchemaParserResult> fields = new LinkedHashSet<>();
		try {
			collectionMap.forEach((k,v) -> {
				FieldSchemaParserResult field = fieldResolver.assemble(k, v);
				
				fields.add(field);
			});
		}catch(Exception e) {
			throw new RuntimeException("Collection " + name + " cannot be resolved", e);
		}
		
		return new CollectionSchemaParserResult(name, fields);
	}
	
}
