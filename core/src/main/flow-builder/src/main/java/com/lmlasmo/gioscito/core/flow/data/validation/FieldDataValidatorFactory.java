package com.lmlasmo.gioscito.core.flow.data.validation;

import com.lmlasmo.gioscito.core.flow.content.compiler.factory.NestedContentSupport;
import com.lmlasmo.gioscito.core.schema.FieldSchema;

public interface FieldDataValidatorFactory extends NestedContentSupport {

	FieldDataValidator create(FieldSchema fieldSchema);
	
	boolean supports(FieldSchema fieldSchema);
	
}
