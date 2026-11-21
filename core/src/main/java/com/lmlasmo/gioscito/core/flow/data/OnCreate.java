package com.lmlasmo.gioscito.core.flow.data;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.content.Content;

public interface OnCreate {

	ReactiveSingler<Content> on(ReactiveSingler<Content> content);
	
}
