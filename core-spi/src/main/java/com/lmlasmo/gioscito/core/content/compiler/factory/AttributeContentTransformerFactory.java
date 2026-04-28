package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.content.model.AttributeContentTransformer;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

public interface AttributeContentTransformerFactory {

	AttributeContentTransformer create(CollectionScheme collection);
	
	boolean supports(CollectionScheme collection);
	
}
