package com.lmlasmo.gioscito.schema.property.defaultoption;

import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.schema.FieldSchema;

public interface DefaultPropertyOption {

	String getName();
	
	UnaryOperator<Object> resolveDefault(FieldSchema field);
	
}
