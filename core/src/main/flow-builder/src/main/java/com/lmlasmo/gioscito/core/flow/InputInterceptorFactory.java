package com.lmlasmo.gioscito.core.flow;

import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.StructSchema;

public interface InputInterceptorFactory {

	InputInterceptor create(StructSchema struct, PipeSchema pipe);
	
	InputInterceptor create(StructSchema struct, PipeStep pipe);
	
	boolean supports(StructSchema struct, PipeSchema pipe);
	
	boolean supports(StructSchema struct, PipeStep step);
	
}
