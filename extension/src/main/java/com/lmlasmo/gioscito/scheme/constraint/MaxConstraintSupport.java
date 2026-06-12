package com.lmlasmo.gioscito.scheme.constraint;

import com.lmlasmo.gioscito.scheme.constraint.support.MaxConstraintParser;
import com.lmlasmo.gioscito.scheme.constraint.support.MaxContentValidatorFactory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MaxConstraintSupport {
	
	public static MaxConstraintParser constraintParser() {
		return new MaxConstraintParser();
	}
	
	public static MaxContentValidatorFactory contentValidatorFactory() {
		return new MaxContentValidatorFactory();
	}

}
