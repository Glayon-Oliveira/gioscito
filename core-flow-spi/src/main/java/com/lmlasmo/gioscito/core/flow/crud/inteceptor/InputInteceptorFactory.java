package com.lmlasmo.gioscito.core.flow.crud.inteceptor;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

public interface InputInteceptorFactory {

	InputInteceptor create(CollectionScheme collection);
	
	boolean supports(CollectionScheme collection, CRUDOperationType type);
	
}
