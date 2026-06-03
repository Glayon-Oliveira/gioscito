package com.lmlasmo.gioscito.schema.property.defaultproperty;

import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.schema.model.FieldSchema;

public interface DefaultPropertyOption {

	String getName();
	
	UnaryOperator<Object> resolveDefault(FieldSchema field);
	
}
