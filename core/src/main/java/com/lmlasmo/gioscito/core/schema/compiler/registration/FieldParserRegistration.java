package com.lmlasmo.gioscito.core.schema.compiler.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.util.Registration;

public interface FieldParserRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(FieldParserRegistry.class);
	}
	
}
