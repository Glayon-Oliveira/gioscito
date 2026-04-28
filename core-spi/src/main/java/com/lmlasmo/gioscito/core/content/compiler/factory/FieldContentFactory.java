package com.lmlasmo.gioscito.core.content.compiler.factory;

import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

interface FieldContentFactory<T> {

	public T create(FullScheme scheme, FieldScheme fieldScheme);
	
	public boolean supports(FieldScheme fieldScheme);
	
}
