package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;

public interface FieldSchemaTransformer extends ComponentTransformer {

	public FieldSchema transform(FullSchema schema, FieldSchema fieldSchema);
	
}
