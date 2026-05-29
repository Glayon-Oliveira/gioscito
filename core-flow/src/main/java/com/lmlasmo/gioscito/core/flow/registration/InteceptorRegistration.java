package com.lmlasmo.gioscito.core.flow.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InteceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.util.Registration;

public interface InteceptorRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(
				InteceptorFactoryRegistry.class,
				CRUDRepository.class
				);
	}

}
