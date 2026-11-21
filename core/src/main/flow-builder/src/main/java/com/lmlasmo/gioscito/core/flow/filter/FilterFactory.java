package com.lmlasmo.gioscito.core.flow.filter;

import com.lmlasmo.gioscito.core.schema.PipeSchema;

public interface FilterFactory {

	Filter create(PipeSchema pipe);
	
	boolean supports(PipeSchema pipe);
	
}
