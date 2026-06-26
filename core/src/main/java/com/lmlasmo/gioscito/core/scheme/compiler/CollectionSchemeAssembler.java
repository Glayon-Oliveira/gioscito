package com.lmlasmo.gioscito.core.scheme.compiler;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.CollectionSchemeParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldSchemeParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.system.CollectionReservedFieldNames;
import com.lmlasmo.gioscito.core.system.SystemField;

import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@AllArgsConstructor
public class CollectionSchemeAssembler {

	@NonNull private FieldSchemeAssembler fieldResolver;
	private Set<String> reservedFieldNames;
	
	public CollectionSchemeParserResult assemble(@NonNull String name, @NonNull Map<String, Object> collectionMap) {
		if(!name.matches(FullSchemeAssembler.COMPONENT_NAMING_REGEX)) {
			throw new RuntimeException("Collection name must contain at least one letter and only letters, numbers, '_' and '-' are allowed");
		}
		
		Set<FieldSchemeParserResult> fields = new LinkedHashSet<>();
		
		try {
			collectionMap.forEach((k,v) -> {
				FieldSchemeParserResult field = null;
				
				if(reservedFieldNames().contains(k)) {
					field = new FieldSchemeParserResult(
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
		
		return new CollectionSchemeParserResult(name, fields);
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
