package com.lmlasmo.gioscito.core.flow.registration;

import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;

public interface HookRegistration {

	public void register(HookFactoryRegistry registry);
	
}
