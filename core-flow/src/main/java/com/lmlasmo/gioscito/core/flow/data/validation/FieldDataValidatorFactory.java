package com.lmlasmo.gioscito.core.flow.data.validation;

import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

public interface FieldDataValidatorFactory {

	FieldDataValidator create(FieldScheme fieldScheme);
	
	boolean supports(FieldScheme fieldScheme);
	
}
