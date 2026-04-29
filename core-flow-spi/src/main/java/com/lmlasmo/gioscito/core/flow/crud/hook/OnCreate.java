package com.lmlasmo.gioscito.core.flow.crud.hook;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;

public interface OnCreate {

	ReactiveSingler<Content> on(ReactiveSingler<Content> content);
	
}
