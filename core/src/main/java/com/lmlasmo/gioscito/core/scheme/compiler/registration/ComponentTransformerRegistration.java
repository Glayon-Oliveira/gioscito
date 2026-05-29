package com.lmlasmo.gioscito.core.scheme.compiler.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.util.Registration;

public interface ComponentTransformerRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(ComponentTransformerRegistry.class);
	}
	
}
