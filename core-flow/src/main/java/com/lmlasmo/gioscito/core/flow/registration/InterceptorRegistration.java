package com.lmlasmo.gioscito.core.flow.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.interceptor.InterceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.util.Registration;

public interface InterceptorRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(
				InterceptorFactoryRegistry.class,
				CRUDRepository.class
				);
	}

}
