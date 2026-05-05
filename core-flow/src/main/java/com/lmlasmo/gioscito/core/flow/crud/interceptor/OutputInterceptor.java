package com.lmlasmo.gioscito.core.flow.crud.interceptor;

import com.lmlasmo.gioscito.core.flow.publisher.ReactivePublisher;

public interface OutputInterceptor {

	<U extends ReactivePublisher<R>, R> U intecept(U publisher);
	
}
