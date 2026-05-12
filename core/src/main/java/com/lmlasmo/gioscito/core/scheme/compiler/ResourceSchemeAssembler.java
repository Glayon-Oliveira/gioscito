package com.lmlasmo.gioscito.core.scheme.compiler;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.ResourcePropertyParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.ResourceSchemeParserResult;
import com.lmlasmo.gioscito.core.scheme.model.ResourceProperty;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ResourceSchemeAssembler {
	
	@NonNull private ResourceComponentResolver resourceResolver;

	public ResourceSchemeParserResult resolve(@NonNull String name, Object value) {
		if(!name.matches(FullSchemeAssembler.COMPONENT_NAMING_REGEX)) {
			throw new RuntimeException("Resource name must contain at least one letter and only letters, numbers, '_' and '-' are allowed");
		}
		
		Set<ResourcePropertyParserResult<? extends ResourceProperty>> properties = new LinkedHashSet<>();
		
		try {
			ResourcePropertyParserResult<?> property = resourceResolver.resolveProperties(name, value);
			properties.add(property);
		}catch(Exception e) {
			throw new RuntimeException("Failed parser ResourceScheme", e);
		}
		
		return new ResourceSchemeParserResult(name, properties);
	}
	
}
