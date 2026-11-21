package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.schema.ResourceProperty;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourcePropertyParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceSchemaParserResult;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ResourceSchemaAssembler {
	
	@NonNull private ResourceComponentResolver resourceResolver;
	
	public ResourceSchemaAssembler(@NonNull GioscitoContext context) {
		this(new ResourceComponentResolver(context));
	}

	public ResourceSchemaParserResult assemble(@NonNull String name, Object value) {
		if(!name.matches(FullSchemaAssembler.COMPONENT_NAMING_REGEX)) {
			throw new RuntimeException("Resource name must contain at least one letter and only letters, numbers, '_' and '-' are allowed");
		}
		
		Set<ResourcePropertyParserResult<? extends ResourceProperty>> properties = new LinkedHashSet<>();
		
		try {
			ResourcePropertyParserResult<?> property = resourceResolver.resolveProperties(name, value);
			properties.add(property);
		}catch(Exception e) {
			throw new RuntimeException("Failed parser ResourceSchema", e);
		}
		
		return new ResourceSchemaParserResult(name, properties);
	}
	
}
