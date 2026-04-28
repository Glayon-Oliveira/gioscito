package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.content.model.AttributeContentTransformer;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;

public interface AttributeContentTransformerFactory {

	AttributeContentTransformer create(CollectionSchema collection);
	
	boolean supports(CollectionSchema collection);
	
}
