package com.lmlasmo.gioscito.core.flow;

import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;

public interface InputInterceptor {

	<T extends ContentDefinition> ReactiveSingler<T> intecept(ReactiveSingler<T> singler);
	
}
