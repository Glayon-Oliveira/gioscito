package com.lmlasmo.gioscito.core.scheme.compiler.registration;

import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformerRegistry;

public interface ComponentTransformerRegistration {
	
	public void register(ComponentTransformerRegistry registry);
	
}
