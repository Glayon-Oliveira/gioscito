package com.lmlasmo.gioscito.core.flow.filter;

import com.lmlasmo.gioscito.core.schema.PipeSchema;

public interface TopFilterChainFactory {

	TopFilterChain create(PipeSchema pipe);
	
	boolean supports(PipeSchema pipe);
	
}
