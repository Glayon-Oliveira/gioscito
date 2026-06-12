package com.lmlasmo.gioscito.schema.constraint;

import com.lmlasmo.gioscito.schema.constraint.support.FutureConstraintParser;
import com.lmlasmo.gioscito.schema.constraint.support.FutureContentValidatorFactory;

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
