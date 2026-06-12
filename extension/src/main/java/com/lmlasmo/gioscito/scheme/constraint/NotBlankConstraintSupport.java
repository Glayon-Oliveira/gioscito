package com.lmlasmo.gioscito.scheme.constraint;

import com.lmlasmo.gioscito.scheme.constraint.support.NotBlankConstraintParser;
import com.lmlasmo.gioscito.scheme.constraint.support.NotBlankContentValidatorFactory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NotBlankConstraintSupport {
	
	public static NotBlankConstraintParser constraintParser() {
		return new NotBlankConstraintParser();
	}
	
	public static NotBlankContentValidatorFactory contentValidatorFactory() {
		return new NotBlankContentValidatorFactory();
	}

}
