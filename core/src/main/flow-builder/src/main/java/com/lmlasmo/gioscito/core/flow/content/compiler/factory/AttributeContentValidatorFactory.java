package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import com.lmlasmo.gioscito.core.flow.content.AttributeContentValidator;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;

public interface AttributeContentValidatorFactory {

	AttributeContentValidator create(CollectionSchema collection);
	
	boolean supports(CollectionSchema collection);
	
}
