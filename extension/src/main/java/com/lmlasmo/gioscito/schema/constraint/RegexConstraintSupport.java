package com.lmlasmo.gioscito.schema.constraint;

import com.lmlasmo.gioscito.schema.constraint.support.RegexConstraintParser;
import com.lmlasmo.gioscito.schema.constraint.support.RegexContentValidatorFactory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RegexConstraintSupport {
	
	public static RegexConstraintParser constraintParser() {
		return new RegexConstraintParser();
	}
	
	public static RegexContentValidatorFactory contentValidatorFactory() {
		return new RegexContentValidatorFactory();
	}

}
