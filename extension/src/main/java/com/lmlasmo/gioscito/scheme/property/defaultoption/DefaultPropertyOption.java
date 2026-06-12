package com.lmlasmo.gioscito.scheme.property.defaultoption;

import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

public interface DefaultPropertyOption {

	String getName();
	
	UnaryOperator<Object> resolveDefault(FieldScheme field);
	
}
