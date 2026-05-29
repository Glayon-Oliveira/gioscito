package com.lmlasmo.gioscito.core.schema.compiler.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.util.Registration;

public interface ComponentTransformerRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(ComponentTransformerRegistry.class);
	}
	
}
