package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.content.model.ResourceContentValidator;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

public interface ResourceContentValidatorFactory {

	public ResourceContentValidator create(FullScheme scheme, CollectionScheme collectionScheme);
	
	public boolean supports(FullScheme scheme, CollectionScheme collectionScheme);
	
}
