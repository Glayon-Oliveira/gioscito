package com.lmlasmo.gioscito.core.flow.data.validation;

import com.lmlasmo.gioscito.core.schema.model.FieldSchema;

public interface FieldDataValidatorFactory {

	FieldDataValidator create(FieldSchema fieldSchema);
	
	boolean supports(FieldSchema fieldSchema);
	
}
