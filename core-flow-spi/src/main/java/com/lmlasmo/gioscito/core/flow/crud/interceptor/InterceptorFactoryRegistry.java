package com.lmlasmo.gioscito.core.flow.crud.interceptor;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class InterceptorFactoryRegistry extends CloseableRegistry {
	
	private LinkedHashSet<InputInterceptorFactory> originalInputFactories = new LinkedHashSet<>();	
	private LinkedHashSet<OutputInterceptorFactory> originalOutputFactories = new LinkedHashSet<>();
	
	@Getter
	private Set<InputInterceptorFactory> inputFactories = Collections.unmodifiableSet(originalInputFactories);
	
	@Getter
	private Set<OutputInterceptorFactory> outputFactories = Collections.unmodifiableSet(originalOutputFactories);
	
	public InterceptorFactoryRegistry addInput(InputInterceptorFactory factory) {
		super.add(factory, originalInputFactories);
		return this;
	}
	
	public InterceptorFactoryRegistry addOutput(OutputInterceptorFactory factory) {
		if(factory instanceof TopOutputInterceptorFactory topFactory) {
			return addTopOutputFactory(topFactory);
		}
		
		super.add(factory, originalOutputFactories);
		return this;
	}
	
	private InterceptorFactoryRegistry addTopOutputFactory(TopOutputInterceptorFactory factory) {
		LinkedHashSet<OutputInterceptorFactory> factories = new LinkedHashSet<>();
		factories.add(factory);
		factories.addAll(originalOutputFactories);
		
		originalOutputFactories.clear();
		originalOutputFactories.addAll(factories);
		
		return this;
	}
	
}
