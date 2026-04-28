package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;

public interface FieldSchemaValidator extends ComponentValidator {

	public ComponentValidationResult validate(FullSchema schema, FieldSchema fieldSchema);
	
}
