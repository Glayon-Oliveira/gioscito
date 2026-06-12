package com.lmlasmo.gioscito.scheme.constraint;

import com.lmlasmo.gioscito.scheme.constraint.support.NotNullConstraintParser;
import com.lmlasmo.gioscito.scheme.constraint.support.NotNullContentValidatorFactory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NotNullConstraintSupport {
	
	public static NotNullConstraintParser constraintParser() {
		return new NotNullConstraintParser();
	}
	
	public static NotNullContentValidatorFactory contentValidatorFactory() {
		return new NotNullContentValidatorFactory();
	}

}