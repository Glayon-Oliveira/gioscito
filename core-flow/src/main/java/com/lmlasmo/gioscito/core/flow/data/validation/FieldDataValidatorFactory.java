package com.lmlasmo.gioscito.core.flow.data.validation;

import com.lmlasmo.gioscito.core.content.compiler.factory.NestedContentSupport;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;

public interface FieldDataValidatorFactory extends NestedContentSupport {

	FieldDataValidator create(FieldSchema fieldSchema);
	
	boolean supports(FieldSchema fieldSchema);
	
}
