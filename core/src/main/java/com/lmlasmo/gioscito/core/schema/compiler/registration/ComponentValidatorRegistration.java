package com.lmlasmo.gioscito.core.schema.compiler.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.util.Registration;

public interface ComponentValidatorRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(ComponentValidatorRegistry.class);
	}
	
}
