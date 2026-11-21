package com.lmlasmo.gioscito.core.flow.filter;

import java.util.ArrayList;
import java.util.List;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.schema.PipeSchema;

import lombok.NonNull;

public class FilterChainAssembler {

	private FilterFactoryRegistry registry;
	
	public FilterChainAssembler(@NonNull FilterFactoryRegistry registry) {
		if(!registry.isClosed()) throw new IllegalStateException("FilterFactoryRegistry must be closed");
		
		this.registry = registry;
	}
	
	public FilterChainAssembler(@NonNull GioscitoContext context) {
		this(context.getFilterFactoryRegistry());
	}
	
	public FilterChain assemble(PipeSchema pipe) {
		List<Filter> filters = new ArrayList<>();
		filters.add(new TopFilterDispatcher(registry.getFilterChainFactories()));
		
		for(FilterFactory factory: registry.getFilterFactories()) {
			if(factory.supports(pipe)) {
				filters.add(factory.create(pipe));
			}
		}
		
		FilterChain chain = new FilterChain(filters);
		return chain;
	}
	
}
