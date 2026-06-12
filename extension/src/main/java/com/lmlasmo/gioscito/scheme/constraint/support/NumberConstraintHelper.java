package com.lmlasmo.gioscito.scheme.constraint.support;

import java.math.BigDecimal;
import java.math.BigInteger;

public class NumberConstraintHelper {
	
	public static final String NUMERIC_REGEX = "^-?\\d+(\\.\\d+)?$";

	public static BigDecimal toBigDecimal(Number value) {
		if(value instanceof BigDecimal bDecimal) return bDecimal;
		if(value instanceof BigInteger bInteger) return new BigDecimal(bInteger);
		
		return new BigDecimal(value.toString());
	}
	
}
