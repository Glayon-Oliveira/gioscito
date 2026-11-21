package com.lmlasmo.gioscito.core.flow.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.PipeStepExecutorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.util.Registration;

public interface PipeStepExecutorRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(
				PipeStepExecutorFactoryRegistry.class,
				CRUDRepository.class
				);
	}

}
