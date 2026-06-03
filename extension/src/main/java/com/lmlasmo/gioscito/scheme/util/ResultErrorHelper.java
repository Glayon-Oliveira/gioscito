package com.lmlasmo.gioscito.scheme.util;

import java.util.function.Function;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.ComponentParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;

public interface ResultErrorHelper {
	
	public static <T extends ComponentParserResult<? extends U>, U> T mountError(String name, String message, Function<ComponentParserError, T> func) {
		ComponentParserError error = new ComponentParserError(
				name,
				message
				);
		
		return func.apply(error);
	}
	
	public static <T extends ComponentParserResult<? extends U>, U> T mountError(String name, String message, ComponentParserError subError,
			Function<ComponentParserError, T> func) {
		
		ComponentParserError error = new ComponentParserError(
				name,
				message,
				subError
				);
		
		return func.apply(error);
	}
	
	public static FieldConstraintParserResult<? extends FieldConstraint> mountConstraintError(String name, String message) {
		return ResultErrorHelper.mountError(name, message, er -> new FieldConstraintParserResult<>(er));
	}
	
	public static FieldConstraintParserResult<? extends FieldConstraint> mountConstraintError(String name, String message, ComponentParserError subError) {
		return ResultErrorHelper.mountError(name, message, subError, er -> new FieldConstraintParserResult<>(er));
	}

	public static FieldPropertyParserResult<? extends FieldProperty> mountPropertyError(String name, String message) {
		return ResultErrorHelper.mountError(name, message, er -> new FieldPropertyParserResult<>(er));
	}
	
	public static FieldPropertyParserResult<? extends FieldProperty> mountPropertyError(String name, String message, ComponentParserError subError) {
		return ResultErrorHelper.mountError(name, message, subError, er -> new FieldPropertyParserResult<>(er));
	}
	
	public static FieldTypeParserResult<? extends FieldType> mountTypeError(String name, String message) {
		return ResultErrorHelper.mountError(name, message, er -> new FieldTypeParserResult<>(er));
	}
	
	public static FieldTypeParserResult<? extends FieldType> mountTypeError(String name, String message, ComponentParserError subError) {
		return ResultErrorHelper.mountError(name, message, subError, er -> new FieldTypeParserResult<>(er));
	}
	
}
