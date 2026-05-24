package com.lmlasmo.gioscito.core.flow.filter;

import java.util.Iterator;
import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class FilterFactoryRegistry extends CloseableRegistry {

	public Set<FilterFactory> getFactories() {
		return super.get(FilterFactory.class);
	}
	
	public FilterFactoryRegistry add(FilterFactory factory) {
		if(factory instanceof TopFilterDispatcherFactory dispatcherFactory) {
			addTopFilterDispatcher(dispatcherFactory);
		}else {
			super.add(factory, FilterFactory.class);
		}
		
		return this;
	}
	
	private void addTopFilterDispatcher(TopFilterDispatcherFactory factory) {
		Set<FilterFactory> factories = getFactories();
		Iterator<FilterFactory> iterator = factories.iterator();
		
		if(iterator.hasNext()) {
			super.addBefore(factory, iterator.next().getClass(), FilterFactory.class);
		}else {
			super.add(factory, FilterFactory.class);
		}
	}
	
}
