package com.lmlasmo.gioscito.core.flow.crud.inteceptor;

import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class InteceptorFactoryRegistry extends CloseableRegistry {
	
	public Set<InputInteceptorFactory> getInputFactories() {
		return super.get(InputInteceptorFactory.class);
	}
	
	public Set<OutputInteceptorFactory> getOutputFactories() {
		return super.get(OutputInteceptorFactory.class);
	}
	
	public InteceptorFactoryRegistry addInput(InputInteceptorFactory factory) {
		super.add(factory, InputInteceptorFactory.class);
		return this;
	}
	
	public InteceptorFactoryRegistry addOutput(OutputInteceptorFactory factory) {
		if(factory instanceof TopOutputInteceptorFactory topFactory) {
			return addTopOutputFactory(topFactory);
		}
		
		super.add(factory, OutputInteceptorFactory.class);
		return this;
	}
	
	private InteceptorFactoryRegistry addTopOutputFactory(TopOutputInteceptorFactory factory) {
		for(OutputInteceptorFactory fac: getOutputFactories()) {
			if(fac instanceof TopOutputInteceptorFactory) continue;
			
			super.addBefore(factory, fac.getClass(), OutputInteceptorFactory.class);
			break;
		}
		
		return this;
	}
	
}
