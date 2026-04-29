package com.lmlasmo.gioscito.core.flow.filter;

import java.util.ArrayList;
import java.util.List;

import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

import lombok.NonNull;

public class FilterChainAssembler {

	private FilterFactoryRegistry registry;
	
	public FilterChainAssembler(@NonNull FilterFactoryRegistry registry) {
		if(!registry.isClosed()) throw new IllegalStateException("FilterFactoryRegistry must be closed");
		
		this.registry = registry;
	}
	
	public FilterChain assemble(CollectionScheme collection) {
		List<Filter> filters = new ArrayList<>();
		
		for(FilterFactory factory: registry.getFactories()) {
			if(factory.supports(collection)) {
				filters.add(factory.create(collection));
			}
		}
		
		FilterChain chain = new FilterChain(filters);
		
		return chain;
	}
	
}
