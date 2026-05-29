package com.lmlasmo.gioscito.core.flow.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.util.Registration;

public interface HookRegistration extends Registration {
	
	@Override
	default Set<Class<?>> requires() {
		return Set.of(HookFactoryRegistry.class);
	}
	
}
