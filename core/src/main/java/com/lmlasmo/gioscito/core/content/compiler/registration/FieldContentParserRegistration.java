package com.lmlasmo.gioscito.core.content.compiler.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.util.Registration;

public interface FieldContentParserRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(FieldContentParserFactoryRegistry.class);
	}

}
