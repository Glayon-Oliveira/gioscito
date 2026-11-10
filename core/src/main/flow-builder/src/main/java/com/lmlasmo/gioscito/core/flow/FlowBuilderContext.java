package com.lmlasmo.gioscito.core.flow;

import com.lmlasmo.gioscito.core.flow.crud.interceptor.InterceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.filter.FilterFactoryRegistry;

public interface FlowBuilderContext extends ContentBuilderContext {
	
	public FilterFactoryRegistry getFilterFactoryRegistry();

	public InterceptorFactoryRegistry getInterceptorFactoryRegistry();

	public DataValidatorFactoryRegistry getDataValidatorFactoryRegistry();

	public CRUDRepository getRepository();
	
}
