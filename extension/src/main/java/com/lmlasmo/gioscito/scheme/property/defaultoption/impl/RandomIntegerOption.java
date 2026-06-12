package com.lmlasmo.gioscito.scheme.property.defaultoption.impl;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.scheme.constraint.MaxConstraint;
import com.lmlasmo.gioscito.scheme.constraint.MinConstraint;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.scheme.util.ExtractHelper;

import lombok.Getter;

@Getter
public class RandomIntegerOption implements DefaultPropertyOption {
	
	private final String name = RandomIntegerOptionParser.NAME;

	@Override
	public UnaryOperator<Object> resolveDefault(FieldScheme field) {
		MaxConstraint max = ExtractHelper.extractConstraint(field, MaxConstraint.class)
				.orElse(null);
		
		MinConstraint min = ExtractHelper.extractConstraint(field, MinConstraint.class)
				.orElse(null);
		
		long maxValue = (max != null) 
				? max.getValue().longValue()
				: Long.MAX_VALUE;
		
		long minValue = (min != null) 
				? min.getValue().longValue()
				: Long.MIN_VALUE;
		
		return value -> {
			if(value != null) return value;
			
			return ThreadLocalRandom.current().nextLong(minValue, maxValue);
		};
	}
	
	
	public static RandomIntegerOptionParser optionParser() {
		return new RandomIntegerOptionParser();
	}
	
	public static RandomIntegerOptionValidator optionValidator() {
		return new RandomIntegerOptionValidator();
	}
	
}
