package com.lmlasmo.gioscito.core.flow.filter;

import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;

public interface TopFilterChainFactory {

	TopFilterChain create(CollectionSchema collection);
	
	boolean supports(CollectionSchema collection);
	
}
