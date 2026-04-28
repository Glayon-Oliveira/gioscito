package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.content.model.AttributeContentValidator;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

public interface AttributeContentValidatorFactory {

	AttributeContentValidator create(CollectionScheme collection);
	
	boolean supports(CollectionScheme collection);
	
}
