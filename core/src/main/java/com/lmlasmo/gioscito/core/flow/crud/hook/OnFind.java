package com.lmlasmo.gioscito.core.flow.crud.hook;

import com.lmlasmo.gioscito.core.flow.ReactivePublisher;
import com.lmlasmo.gioscito.core.flow.content.Content;

public interface OnFind {

	<U extends ReactivePublisher<Content>> U on(U find);
	
}
