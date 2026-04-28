package com.lmlasmo.gioscito.core.schema.compiler.registration;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;

public interface ComponentTransformerRegistration {
	
	public void register(ComponentTransformerRegistry registry);
	
}
