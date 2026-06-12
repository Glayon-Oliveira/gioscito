package com.lmlasmo.gioscito.scheme.constraint;

import com.lmlasmo.gioscito.scheme.constraint.support.FutureConstraintParser;
import com.lmlasmo.gioscito.scheme.constraint.support.FutureContentValidatorFactory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FutureConstraintSupport {
	
	public static FutureConstraintParser constraintParser() {
		return new FutureConstraintParser();
	}
	
	public static FutureContentValidatorFactory contentValidatorFactory() {
		return new FutureContentValidatorFactory();
	}

}
