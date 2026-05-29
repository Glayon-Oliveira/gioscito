package com.lmlasmo.gioscito.core.scheme.compiler.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.util.Registration;

public interface ResourceComponentParserRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(ResourceComponentParserRegistry.class);
	}
	
}
