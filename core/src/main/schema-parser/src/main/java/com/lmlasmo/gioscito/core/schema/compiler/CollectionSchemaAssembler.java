package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.schema.CollectionReservedFieldNames;
import com.lmlasmo.gioscito.core.schema.SystemField;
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
	
	public CollectionSchemaAssembler(@NonNull GioscitoContext context) {
		this(
			new FieldSchemaAssembler(context),
			context.getCollectionReservedFieldNames()
				.stream()
				.map(s -> s.getName())
				.collect(Collectors.toSet())
		);
	}
	
	public CollectionSchemaParserResult assemble(@NonNull String name, @NonNull Map<String, Object> collectionMap) {
		if(!name.matches(FullSchemaAssembler.COMPONENT_NAMING_REGEX)) {
			throw new RuntimeException("Collection name must contain at least one letter and only letters, numbers, '_' and '-' are allowed");
		}
		
		Set<FieldSchemaParserResult> fields = new LinkedHashSet<>();
		
		try {
			collectionMap.forEach((k,v) -> {
				FieldSchemaParserResult field = null;
				
				if(reservedFieldNames().contains(k)) {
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
	
	public Set<String> reservedFieldNames() {
		return Stream.concat(
				(this.reservedFieldNames != null)
					? this.reservedFieldNames.stream()
					: Stream.empty(),
					new CollectionReservedFieldNames()
					.stream()
					.map(SystemField::getName)
				)
				.collect(Collectors.toSet());
	}
	
}
