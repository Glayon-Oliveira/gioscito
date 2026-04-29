package com.lmlasmo.gioscito.core.flow.crud.hook;

import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;

public interface OnUpdate {

	<R> ReactiveSingler<R> on(ReactiveSingler<R> content);
	
}
