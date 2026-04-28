package com.lmlasmo.gioscito.core.scheme.compiler.parser;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class FieldSchemeParserResult {
	
	@NonNull private String name;
	
	@NonNull private FieldTypeParserResult<? extends FieldType> type;	
	@NonNull private Set<FieldPropertyParserResult<? extends FieldProperty>> properties;
	@NonNull private Set<FieldConstraintParserResult<? extends FieldConstraint>> constraints;
		
	public FieldScheme get() {
		if(isFailure()) throw new UnsupportedOperationException("The parse of field '" + name +"' is failure");
		
		FieldType type = this.type.getValue();
		
		Set<FieldProperty> properties = this.properties.stream()
				.map(ComponentParserResult::getValue)
				.collect(Collectors.toUnmodifiableSet());
		
		Set<FieldConstraint> constraints = this.constraints.stream()
				.map(ComponentParserResult::getValue)
				.collect(Collectors.toUnmodifiableSet());
		
		return new FieldScheme(name, type, properties, constraints);
	}
		
	public boolean isSuccessful() {
		boolean success = Stream.concat(
				properties.stream(), 
				constraints.stream()
				)
				.map(ComponentParserResult::isSuccessful)
				.reduce(true, Boolean::logicalAnd);
		
		return success && type.isSuccessful();
	}
		
	public boolean isFailure() {
		return !isSuccessful();
	}
	
}
