package com.lmlasmo.gioscito.core.scheme.compiler.parser;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class StructSchemeParserResult {
		
	@NonNull private String name;
	@NonNull private Set<FieldSchemeParserResult> fields;
	
	public StructScheme get() {
		if(isFailure()) throw new UnsupportedOperationException("The parse of struct '" + name +"' is failure");
		
		Set<FieldScheme> fields = this.fields
				.stream()
				.map(FieldSchemeParserResult::get)
				.collect(Collectors.toUnmodifiableSet());
		
		return new StructScheme(name, fields);
	}

	public boolean isSuccessful() {
		return fields.stream()
				.map(FieldSchemeParserResult::isSuccessful)
				.reduce(true, Boolean::logicalAnd);
	}
		
	public boolean isFailure() {
		return !isSuccessful();
	}
	
}
