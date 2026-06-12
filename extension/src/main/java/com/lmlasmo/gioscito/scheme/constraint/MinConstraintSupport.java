package com.lmlasmo.gioscito.scheme.constraint;

import com.lmlasmo.gioscito.scheme.constraint.support.MinConstraintParser;
import com.lmlasmo.gioscito.scheme.constraint.support.MinContentValidatorFactory;
import com.lmlasmo.gioscito.scheme.constraint.support.MinSchemeValidator;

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
	
	public static MinSchemeValidator schemeValidator() {
		return new MinSchemeValidator();
	}

}
