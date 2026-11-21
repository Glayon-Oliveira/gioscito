package com.lmlasmo.gioscito.core.flow;

import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;

public interface OutputInterceptor {

	<U extends ReactivePublisher<? extends ContentDefinition>> U intecept(U publisher);
	
}
