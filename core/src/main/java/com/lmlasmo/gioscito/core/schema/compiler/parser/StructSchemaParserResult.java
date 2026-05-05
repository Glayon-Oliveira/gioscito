package com.lmlasmo.gioscito.core.schema.compiler.parser;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class StructSchemaParserResult {
		
	@NonNull private String name;
	@NonNull private Set<FieldSchemaParserResult> fields;
	
	public StructSchema get() {
		if(isFailure()) throw new UnsupportedOperationException("The parse of struct '" + name +"' is failure");
		
		Set<FieldSchema> fields = this.fields
				.stream()
				.map(FieldSchemaParserResult::get)
				.collect(Collectors.toUnmodifiableSet());
		
		return new StructSchema(name, fields);
	}

	public boolean isSuccessful() {
		return fields.stream()
				.map(FieldSchemaParserResult::isSuccessful)
				.reduce(true, Boolean::logicalAnd);
	}
		
	public boolean isFailure() {
		return !isSuccessful();
	}
	
}
