package com.lmlasmo.gioscito.core.flow.filter;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class FilterFactoryRegistry extends CloseableRegistry {

	private LinkedHashSet<FilterFactory> originalFactories = new LinkedHashSet<>();
	
	@Getter
	private Set<FilterFactory> factories = Collections.unmodifiableSet(originalFactories);
	
	public FilterFactoryRegistry add(FilterFactory factory) {
		if(factory instanceof TopFilterDispatcherFactory dispatcherFactory) {
			addTopFilterDispatcher(dispatcherFactory);
		}else {
			super.add(factory, originalFactories);
		}
		
		return this;
	}
	
	private void addTopFilterDispatcher(TopFilterDispatcherFactory factory) {
		Set<FilterFactory> factories = new LinkedHashSet<>();
		factories.add(factory);
		factories.addAll(originalFactories);
		
		originalFactories.clear();
		originalFactories.addAll(factories);
	}
	
}
