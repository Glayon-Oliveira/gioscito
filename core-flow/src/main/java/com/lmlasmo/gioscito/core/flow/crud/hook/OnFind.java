package com.lmlasmo.gioscito.core.flow.crud.hook;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.publisher.ReactivePublisher;

public interface OnFind {

	<U extends ReactivePublisher<Content>> U on(U find);
	
}
