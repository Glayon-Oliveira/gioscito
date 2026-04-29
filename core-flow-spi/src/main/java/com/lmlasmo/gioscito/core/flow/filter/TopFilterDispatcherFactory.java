package com.lmlasmo.gioscito.core.flow.filter;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;

public class TopFilterDispatcherFactory implements FilterFactory {
	
	private Set<TopFilterChainFactory> topChainFactories;

	@Override
	public Filter create(CollectionSchema collection) {
		Set<TopFilterChain> chains = topChainFactories.stream()
				.filter(c -> c.supports(collection))
				.map(c -> c.create(collection))
				.collect(Collectors.toSet());
		
		return new TopFilterDispatcher(chains);
	}

	@Override
	public boolean supports(CollectionSchema collection) {
		return true;
	}

}
