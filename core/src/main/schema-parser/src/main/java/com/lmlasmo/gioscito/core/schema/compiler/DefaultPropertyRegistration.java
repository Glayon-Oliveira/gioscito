package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.DefaultPropertyOptionValidatorRegistry;
import com.lmlasmo.gioscito.core.util.Registration;

public interface DefaultPropertyRegistration extends Registration {

	@Override
	default Set<Class<?>> requires() {
		return Set.of(
				DefaultPropertyOptionParserRegistry.class,
				DefaultPropertyOptionValidatorRegistry.class
				);
	}
	
}
