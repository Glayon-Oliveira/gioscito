package com.lmlasmo.gioscito.core.scheme.compiler.postprocess;

import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

public interface ComponentValidator {

	public ComponentValidationResult validate(FullScheme scheme);
	
}
