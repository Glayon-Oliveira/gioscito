package com.lmlasmo.gioscito.scheme.constraint;

import com.lmlasmo.gioscito.scheme.constraint.support.PastConstraintParser;
import com.lmlasmo.gioscito.scheme.constraint.support.PastContentValidatorFactory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class PastConstraintSupport {
	
	public static PastConstraintParser constraintParser() {
		return new PastConstraintParser();
	}
	
	public static PastContentValidatorFactory contentValidatorFactory() {
		return new PastContentValidatorFactory();
	}

}
