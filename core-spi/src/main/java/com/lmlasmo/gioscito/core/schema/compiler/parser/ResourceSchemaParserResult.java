package com.lmlasmo.gioscito.core.schema.compiler.parser;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.schema.model.ResourceProperty;
import com.lmlasmo.gioscito.core.schema.model.ResourceSchema;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ResourceSchemaParserResult {

	@NonNull private String name;
	@NonNull private Set<ResourcePropertyParserResult<? extends ResourceProperty>> properties;
		
	public ResourceSchema get() {
		if(isFailure()) throw new UnsupportedOperationException("The parse of resource '" + name +"' is failure");
		
		Set<ResourceProperty> properties = this.properties.stream()
				.map(ComponentParserResult::getValue)
				.collect(Collectors.toUnmodifiableSet());
		
		return new ResourceSchema(name, properties);
	}
	
	public boolean isSuccessful() {
		return properties.stream()
				.map(ComponentParserResult::isSuccessful)
				.reduce(true, Boolean::logicalAnd);
	}
	
	public boolean isFailure() {
		return !isSuccessful();
	}
	
}
