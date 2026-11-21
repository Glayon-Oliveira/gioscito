package com.lmlasmo.gioscito.core.flow.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.schema.compiler.StepTemplateRegistry;
import com.lmlasmo.gioscito.core.util.Registration;

public interface TemplateRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(
				StepTemplateRegistry.class,
				CRUDRepository.class
				);
	}

}
