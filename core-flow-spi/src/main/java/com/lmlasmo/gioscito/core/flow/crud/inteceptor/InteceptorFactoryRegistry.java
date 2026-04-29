package com.lmlasmo.gioscito.core.flow.crud.inteceptor;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class InteceptorFactoryRegistry extends CloseableRegistry {
	
	private LinkedHashSet<InputInteceptorFactory> originalInputFactories = new LinkedHashSet<>();	
	private LinkedHashSet<OutputInteceptorFactory> originalOutputFactories = new LinkedHashSet<>();
	
	@Getter
	private Set<InputInteceptorFactory> inputFactories = Collections.unmodifiableSet(originalInputFactories);
	
	@Getter
	private Set<OutputInteceptorFactory> outputFactories = Collections.unmodifiableSet(originalOutputFactories);
	
	public InteceptorFactoryRegistry addInput(InputInteceptorFactory factory) {
		super.add(factory, originalInputFactories);
		return this;
	}
	
	public InteceptorFactoryRegistry addOutput(OutputInteceptorFactory factory) {
		if(factory instanceof TopOutputInteceptorFactory topFactory) {
			return addTopOutputFactory(topFactory);
		}
		
		super.add(factory, originalOutputFactories);
		return this;
	}
	
	private InteceptorFactoryRegistry addTopOutputFactory(TopOutputInteceptorFactory factory) {
		LinkedHashSet<OutputInteceptorFactory> factories = new LinkedHashSet<>();
		factories.add(factory);
		factories.addAll(originalOutputFactories);
		
		originalOutputFactories.clear();
		originalOutputFactories.addAll(factories);
		
		return this;
	}
	
}
