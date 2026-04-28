package com.lmlasmo.gioscito.core.scheme.compiler;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldSchemeParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.StructSchemeParserResult;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class StructSchemeAssembler {

	@NonNull private FieldSchemeAssembler fieldResolver;
	
	public StructSchemeParserResult assemble(@NonNull String name, @NonNull Map<String, Object> structMap) {
		Set<FieldSchemeParserResult> fields = new LinkedHashSet<>();
		
		try {
			structMap.forEach((k,v) -> {
				FieldSchemeParserResult field = fieldResolver.assemble(k, v);
				
				fields.add(field);
			});
		}catch(Exception e) {
			throw new RuntimeException("Struct " + name + " cannot be resolved", e);
		}
		
		return new StructSchemeParserResult(name, fields);
	}
	
}
