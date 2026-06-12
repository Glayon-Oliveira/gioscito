package com.lmlasmo.gioscito.scheme.constraint;

import com.lmlasmo.gioscito.scheme.constraint.support.SizeConstraintParser;
import com.lmlasmo.gioscito.scheme.constraint.support.SizeContentValidatorFactory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SizeConstraintSupport {
	
	public static SizeConstraintParser constraintParser() {
		return new SizeConstraintParser();
	}
	
	public static SizeContentValidatorFactory contentValidatorFactory() {
		return new SizeContentValidatorFactory();
	}

}
