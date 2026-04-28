package com.lmlasmo.gioscito.core.scheme.compiler.postprocess;

import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

public interface ComponentTransformer {

	public FullScheme transform(FullScheme scheme);
	
}
