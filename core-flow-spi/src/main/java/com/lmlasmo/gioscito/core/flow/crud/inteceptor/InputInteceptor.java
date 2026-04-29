package com.lmlasmo.gioscito.core.flow.crud.inteceptor;

import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;

public interface InputInteceptor {

	<U extends ReactiveSingler<R>, R> U intecept(U singler);
	
}
