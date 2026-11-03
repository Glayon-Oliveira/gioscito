package com.lmlasmo.gioscito.core.flow.filter;

import java.util.ArrayList;
import java.util.List;

import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;

import lombok.NonNull;

public class FilterChainAssembler {

	private FilterFactoryRegistry registry;
	
	public FilterChainAssembler(@NonNull FilterFactoryRegistry registry) {
		if(!registry.isClosed()) throw new IllegalStateException("FilterFactoryRegistry must be closed");
		
		this.registry = registry;
	}
	
	public FilterChain assemble(CollectionSchema collection) {
		List<Filter> filters = new ArrayList<>();
		filters.add(new TopFilterDispatcher(registry.getFilterChainFactories()));
		
		for(FilterFactory factory: registry.getFilterFactories()) {
			if(factory.supports(collection)) {
				filters.add(factory.create(collection));
			}
		}
		
		FilterChain chain = new FilterChain(filters);
		return chain;
	}
	
}
