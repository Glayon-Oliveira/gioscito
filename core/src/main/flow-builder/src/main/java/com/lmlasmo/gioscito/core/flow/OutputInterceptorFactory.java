package com.lmlasmo.gioscito.core.flow;

import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.StructSchema;

public interface OutputInterceptorFactory {

	OutputInterceptor create(StructSchema struct, PipeStep step);
	
	boolean supports(StructSchema struct, PipeStep step);
	
}
