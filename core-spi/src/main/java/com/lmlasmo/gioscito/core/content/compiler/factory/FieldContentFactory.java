package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.schema.model.FieldSchema;

interface FieldContentFactory<T> {

	public T create(FieldSchema fieldSchema);
	
	public boolean supports(FieldSchema fieldSchema);
	
}
