package com.lmlasmo.gioscito.core.flow.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.util.Registration;

public interface DataValidatorRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(
				DataValidatorFactoryRegistry.class,
				CRUDRepository.class
				);
	}

}
