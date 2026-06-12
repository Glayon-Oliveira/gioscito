package com.lmlasmo.gioscito.schema.constraint;

import com.lmlasmo.gioscito.schema.constraint.support.MaxConstraintParser;
import com.lmlasmo.gioscito.schema.constraint.support.MaxContentValidatorFactory;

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
