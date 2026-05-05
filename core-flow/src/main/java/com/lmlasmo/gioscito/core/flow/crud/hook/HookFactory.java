package com.lmlasmo.gioscito.core.flow.crud.hook;

import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

public interface HookFactory<T> {

	T create(CollectionScheme collection);
	
	boolean supports(CollectionScheme collection);
	
}
