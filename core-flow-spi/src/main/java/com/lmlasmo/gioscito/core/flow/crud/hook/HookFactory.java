package com.lmlasmo.gioscito.core.flow.crud.hook;

import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;

public interface HookFactory<T> {

	T create(CollectionSchema collection);
	
	boolean supports(CollectionSchema collection);
	
}
