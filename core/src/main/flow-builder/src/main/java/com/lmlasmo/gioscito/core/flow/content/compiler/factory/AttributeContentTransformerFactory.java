package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import com.lmlasmo.gioscito.core.flow.content.AttributeContentTransformer;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;

public interface AttributeContentTransformerFactory {

	AttributeContentTransformer create(CollectionSchema collection);
	
	boolean supports(CollectionSchema collection);
	
}
