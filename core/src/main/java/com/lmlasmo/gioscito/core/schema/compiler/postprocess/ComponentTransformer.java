package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import com.lmlasmo.gioscito.core.schema.model.FullSchema;

public interface ComponentTransformer {

	public FullSchema transform(FullSchema schema);
	
}
