package com.lmlasmo.gioscito.core.flow.crud.inteceptor;

import com.lmlasmo.gioscito.core.flow.publisher.ReactivePublisher;

public interface OutputInteceptor {

	<U extends ReactivePublisher<R>, R> U intecept(U publisher);
	
}
