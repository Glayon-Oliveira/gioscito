package com.lmlasmo.gioscito.core.flow.registration;

import com.lmlasmo.gioscito.core.flow.security.SecurityFilterFactoryRegistry;

public interface SecurityFilterRegistration {

	public void register(SecurityFilterFactoryRegistry registry);
	
}
