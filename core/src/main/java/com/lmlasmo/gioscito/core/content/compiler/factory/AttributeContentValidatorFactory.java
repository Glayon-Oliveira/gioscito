package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.content.model.AttributeContentValidator;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;

public interface AttributeContentValidatorFactory {

	AttributeContentValidator create(CollectionSchema collection);
	
	boolean supports(CollectionSchema collection);
	
}
