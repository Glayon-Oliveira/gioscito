package com.lmlasmo.gioscito.core.flow.crud.hook;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler;

public interface OnUpdate {

	<R> ReactiveSingler<R> on(ReactiveSingler<R> content);
	
}
