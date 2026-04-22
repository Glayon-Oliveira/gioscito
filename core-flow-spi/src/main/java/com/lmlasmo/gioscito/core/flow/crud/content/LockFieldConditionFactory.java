package com.lmlasmo.gioscito.core.flow.crud.content;

import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

public interface LockFieldConditionFactory {

	LockFieldCondition create(FieldScheme field, CollectionScheme collection);
	
	boolean supports(FieldScheme field, CollectionScheme collection);
	
}
