package com.lmlasmo.gioscito.core.flow.registration;

import com.lmlasmo.gioscito.core.flow.crud.interceptor.InterceptorFactoryRegistry;

public interface InterceptorRegistration {

	public void register(InterceptorFactoryRegistry registry);
	
}
