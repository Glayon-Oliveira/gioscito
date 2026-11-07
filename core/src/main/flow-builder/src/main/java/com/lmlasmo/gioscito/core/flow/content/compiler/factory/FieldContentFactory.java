package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import com.lmlasmo.gioscito.core.schema.FieldSchema;

interface FieldContentFactory<T> {

	public T create(FieldSchema fieldSchema);
	
	public boolean supports(FieldSchema fieldSchema);
	
}
