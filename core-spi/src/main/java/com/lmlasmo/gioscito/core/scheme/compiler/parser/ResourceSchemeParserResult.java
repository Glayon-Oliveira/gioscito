package com.lmlasmo.gioscito.core.scheme.compiler.parser;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.scheme.model.ResourceProperty;
import com.lmlasmo.gioscito.core.scheme.model.ResourceScheme;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ResourceSchemeParserResult {

	@NonNull private String name;
	@NonNull private Set<ResourcePropertyParserResult<? extends ResourceProperty>> properties;
		
	public ResourceScheme get() {
		if(isFailure()) throw new UnsupportedOperationException("The parse of resource '" + name +"' is failure");
		
		Set<ResourceProperty> properties = this.properties.stream()
				.map(ComponentParserResult::getValue)
				.collect(Collectors.toUnmodifiableSet());
		
		return new ResourceScheme(name, properties);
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
