package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.CollectionSchemaParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldSchemaParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParserResult;

import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@AllArgsConstructor
public class CollectionSchemaAssembler {

	@NonNull private FieldSchemaAssembler fieldResolver;
	private Set<String> reservedFieldNames;
	
	public CollectionSchemaParserResult assemble(@NonNull String name, @NonNull Map<String, Object> collectionMap) {
		if(!name.matches(FullSchemaAssembler.COMPONENT_NAMING_REGEX)) {
			throw new RuntimeException("Collection name must contain at least one letter and only letters, numbers, '_' and '-' are allowed");
		}
		
		Set<FieldSchemaParserResult> fields = new LinkedHashSet<>();
		
		try {
			collectionMap.forEach((k,v) -> {
				FieldSchemaParserResult field = null;
				
				if(reservedFieldNames != null && reservedFieldNames.contains(k)) {
					field = new FieldSchemaParserResult(
							name,
							new FieldTypeParserResult<>(new ComponentParserError(name, "The field name %s is reserved".formatted(k))),
							Set.of(), Set.of()
							);
				}else {
					field = fieldResolver.assemble(k, v);
				}
				
				fields.add(field);
			});
		}catch(Exception e) {
			throw new RuntimeException("Collection " + name + " cannot be resolved", e);
		}
		
		return new CollectionSchemaParserResult(name, fields);
	}
	
}
