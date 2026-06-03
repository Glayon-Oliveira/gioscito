package com.lmlasmo.gioscito.core.flow.data.validation;

import com.lmlasmo.gioscito.core.content.compiler.factory.ContentInnerSupport;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

public interface FieldDataValidatorFactory extends ContentInnerSupport {

	FieldDataValidator create(FieldScheme fieldScheme);
	
	boolean supports(FieldScheme fieldScheme);
	
}
