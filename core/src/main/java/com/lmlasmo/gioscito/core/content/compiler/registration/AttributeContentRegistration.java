package com.lmlasmo.gioscito.core.content.compiler.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.util.Registration;

public interface AttributeContentRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(AttributeContentFactoryRegistry.class);
	}
	
}
