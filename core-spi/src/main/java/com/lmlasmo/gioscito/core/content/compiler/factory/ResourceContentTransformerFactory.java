package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.content.model.ResourceContentTransformer;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

public interface ResourceContentTransformerFactory {

	public ResourceContentTransformer create(FullScheme scheme, CollectionScheme collectionScheme);
	
	public boolean supports(FullScheme scheme);
	
	public boolean supports(FullScheme scheme, CollectionScheme collectionScheme);
	
}
