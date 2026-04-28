package com.lmlasmo.gioscito.core.schema.compiler.registration;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;

public interface ComponentValidatorRegistration {
	
	public void register(ComponentValidatorRegistry registry);
	
}
