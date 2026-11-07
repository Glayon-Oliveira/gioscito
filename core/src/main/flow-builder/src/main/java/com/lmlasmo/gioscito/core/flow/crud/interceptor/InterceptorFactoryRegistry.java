package com.lmlasmo.gioscito.core.flow.crud.interceptor;

import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class InterceptorFactoryRegistry extends CloseableRegistry {
	
	public Set<InputInterceptorFactory> getInputFactories() {
		return super.get(InputInterceptorFactory.class);
	}
	
	public Set<OutputInterceptorFactory> getOutputFactories() {
		return super.get(OutputInterceptorFactory.class);
	}
	
	public InterceptorFactoryRegistry addInput(InputInterceptorFactory factory) {
		super.add(factory, InputInterceptorFactory.class);
		return this;
	}
	
	public InterceptorFactoryRegistry addOutput(OutputInterceptorFactory factory) {
		if(factory instanceof TopOutputInterceptorFactory topFactory) {
			return addTopOutputFactory(topFactory);
		}
		
		super.add(factory, OutputInterceptorFactory.class);
		return this;
	}
	
	private InterceptorFactoryRegistry addTopOutputFactory(TopOutputInterceptorFactory factory) {
		for(OutputInterceptorFactory fac: getOutputFactories()) {
			if(fac instanceof TopOutputInterceptorFactory) continue;
			
			super.addBefore(factory, fac.getClass(), OutputInterceptorFactory.class);
			break;
		}
		
		return this;
	}
	
}
