package com.lmlasmo.gioscito.core.flow.registration;

import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InteceptorFactoryRegistry;

public interface InteceptorRegistration {

	public void register(InteceptorFactoryRegistry registry);
	
}
