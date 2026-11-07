package com.lmlasmo.gioscito.core.flow.crud.interceptor;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler;

public interface InputInterceptor {

	<U extends ReactiveSingler<R>, R> U intecept(U singler);
	
}
