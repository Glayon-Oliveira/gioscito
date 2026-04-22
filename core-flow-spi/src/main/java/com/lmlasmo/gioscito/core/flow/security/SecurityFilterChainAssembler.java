package com.lmlasmo.gioscito.core.flow.security;

import java.util.ArrayList;
import java.util.List;

import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

import lombok.NonNull;

public class SecurityFilterChainAssembler {

	private SecurityFilterFactoryRegistry registry;
	
	public SecurityFilterChainAssembler(@NonNull SecurityFilterFactoryRegistry registry) {
		if(!registry.isClosed()) throw new IllegalStateException("SecurityFilterFactoryRegistry must be closed");
		
		this.registry = registry;
	}
	
	public SecurityFilterChain assemble(CollectionScheme collection) {
		List<SecurityFilter> filters = new ArrayList<>();
		
		for(SecurityFilterFactory factory: registry.getFactories()) {
			if(factory.supports(collection)) {
				filters.add(factory.create(collection));
			}
		}
		
		return new SecurityFilterChain(filters);
	}
	
}
