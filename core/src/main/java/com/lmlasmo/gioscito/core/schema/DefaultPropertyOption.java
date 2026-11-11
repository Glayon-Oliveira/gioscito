package com.lmlasmo.gioscito.core.schema;

import java.util.function.UnaryOperator;

public interface DefaultPropertyOption {

	String getName();

	UnaryOperator<Object> resolveDefault(FieldSchema field);

}
