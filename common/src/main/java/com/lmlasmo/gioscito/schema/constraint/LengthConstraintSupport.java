package com.lmlasmo.gioscito.schema.constraint;

import com.lmlasmo.gioscito.schema.constraint.support.LengthConstraintParser;
import com.lmlasmo.gioscito.schema.constraint.support.LengthContentValidatorFactory;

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
