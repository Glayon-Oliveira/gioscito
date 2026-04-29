package com.lmlasmo.gioscito.core.flow.registration;

import com.lmlasmo.gioscito.core.flow.data.validation.DataValidatorFactoryRegistry;

public interface DataValidatorRegistration {

	public void register(DataValidatorFactoryRegistry registry);
	
}
