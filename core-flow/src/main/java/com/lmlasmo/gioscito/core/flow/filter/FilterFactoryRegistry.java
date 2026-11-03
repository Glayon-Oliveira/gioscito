package com.lmlasmo.gioscito.core.flow.filter;

import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class FilterFactoryRegistry extends CloseableRegistry {

	public Set<FilterFactory> getFilterFactories() {
		return super.get(FilterFactory.class);
	}
	
	public Set<TopFilterChain> getFilterChainFactories() {
		return super.get(TopFilterChain.class);
	}
	
	public FilterFactoryRegistry add(FilterFactory factory) {
		super.add(factory, FilterFactory.class);
		return this;
	}
	
}
