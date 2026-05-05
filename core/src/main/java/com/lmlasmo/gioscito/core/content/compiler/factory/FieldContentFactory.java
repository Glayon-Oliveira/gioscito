package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

interface FieldContentFactory<T> {

	public T create(FieldScheme fieldScheme);
	
	public boolean supports(FieldScheme fieldScheme);
	
}
