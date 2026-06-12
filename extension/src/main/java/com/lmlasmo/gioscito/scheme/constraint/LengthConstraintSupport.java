package com.lmlasmo.gioscito.scheme.constraint;

import com.lmlasmo.gioscito.scheme.constraint.support.LengthConstraintParser;
import com.lmlasmo.gioscito.scheme.constraint.support.LengthContentValidatorFactory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class LengthConstraintSupport {

	public static LengthConstraintParser constraintParser() {
		return new LengthConstraintParser();
	}
	
	public static LengthContentValidatorFactory contentValidatorFactory() {
		return new LengthContentValidatorFactory();
		
	}
	
}
