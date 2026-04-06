package com.lmlasmo.gioscito.core.scheme.compiler.process;

import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

public interface FieldSchemeValidator extends ComponentValidator {

	public ComponentValidationResult validate(FullScheme scheme, FieldScheme fieldScheme);
	
}
