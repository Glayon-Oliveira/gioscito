package com.lmlasmo.gioscito.core.flow.content.compiler.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.util.Registration;

public interface AttributeContentRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(AttributeContentFactoryRegistry.class);
	}
	
}
