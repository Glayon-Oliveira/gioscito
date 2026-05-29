package com.lmlasmo.gioscito.core.content.compiler.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.util.Registration;

public interface FieldContentTransformerRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(FieldContentTransformerFactoryRegistry.class);
	}
	
}
