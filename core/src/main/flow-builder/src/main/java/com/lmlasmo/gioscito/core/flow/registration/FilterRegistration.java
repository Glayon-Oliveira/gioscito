package com.lmlasmo.gioscito.core.flow.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.filter.FilterFactoryRegistry;
import com.lmlasmo.gioscito.core.util.Registration;

public interface FilterRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(
				FilterFactoryRegistry.class,
				CRUDRepository.class
				);
	}
	
}
