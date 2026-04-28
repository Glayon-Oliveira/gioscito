package com.lmlasmo.gioscito.core.scheme.compiler.postprocess;

import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

public interface FieldSchemeTransformer extends ComponentTransformer {

	public FieldScheme transform(FullScheme scheme, FieldScheme fieldScheme);
	
}
