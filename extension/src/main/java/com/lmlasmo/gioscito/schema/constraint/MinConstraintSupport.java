package com.lmlasmo.gioscito.schema.constraint;

import com.lmlasmo.gioscito.schema.constraint.support.MinConstraintParser;
import com.lmlasmo.gioscito.schema.constraint.support.MinContentValidatorFactory;
import com.lmlasmo.gioscito.schema.constraint.support.MinSchemaValidator;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MinConstraintSupport {
	
	public static MinConstraintParser constraintParser() {
		return new MinConstraintParser();
	}
	
	public static MinContentValidatorFactory contentValidatorFactory() {
		return new MinContentValidatorFactory();
	}
	
	public static MinSchemaValidator schemaValidator() {
		return new MinSchemaValidator();
	}

}
