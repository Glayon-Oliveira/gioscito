package com.lmlasmo.gioscito.schema.constraint;

import com.lmlasmo.gioscito.schema.constraint.support.PastConstraintParser;
import com.lmlasmo.gioscito.schema.constraint.support.PastContentValidatorFactory;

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
