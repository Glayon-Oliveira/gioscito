package com.lmlasmo.gioscito.core.flow.crud.interceptor;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;

public interface OutputInterceptorFactory {

	OutputInterceptor create(CollectionSchema collection);
	
	boolean supports(CollectionSchema collection, CRUDOperationType type);
	
}
