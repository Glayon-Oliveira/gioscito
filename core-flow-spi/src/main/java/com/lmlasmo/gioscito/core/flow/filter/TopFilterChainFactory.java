package com.lmlasmo.gioscito.core.flow.filter;

import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

public interface TopFilterChainFactory {

	TopFilterChain create(CollectionScheme collection);
	
	boolean supports(CollectionScheme collection);
	
}
