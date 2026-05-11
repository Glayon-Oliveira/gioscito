package com.lmlasmo.gioscito.core.scheme.compiler;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.CollectionSchemeParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldSchemeParserResult;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionSchemeAssembler {

	@NonNull private FieldSchemeAssembler fieldResolver;
	
	public CollectionSchemeParserResult assemble(@NonNull String name, @NonNull Map<String, Object> collectionMap) {
		if(!name.matches(FullSchemeAssembler.COMPONENT_NAMING_REGEX)) {
			throw new RuntimeException("Collection name must contain at least one letter and only letters, numbers, '_' and '-' are allowed");
		}
		
		Set<FieldSchemeParserResult> fields = new LinkedHashSet<>();
		
		try {
			collectionMap.forEach((k,v) -> {
				FieldSchemeParserResult field = fieldResolver.assemble(k, v);
				
				fields.add(field);
			});
		}catch(Exception e) {
			throw new RuntimeException("Collection " + name + " cannot be resolved", e);
		}
		
		return new CollectionSchemeParserResult(name, fields);
	}
	
}
