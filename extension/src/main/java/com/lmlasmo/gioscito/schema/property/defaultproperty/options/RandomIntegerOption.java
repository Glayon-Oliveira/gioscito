package com.lmlasmo.gioscito.schema.property.defaultproperty.options;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.schema.constraint.MaxConstraint;
import com.lmlasmo.gioscito.schema.constraint.MinConstraint;
import com.lmlasmo.gioscito.schema.property.defaultproperty.DefaultPropertyOption;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;

import lombok.Getter;

@Getter
public class RandomIntegerOption implements DefaultPropertyOption {
	
	private final String name = "random_integer";

	@Override
	public UnaryOperator<Object> resolveDefault(FieldSchema field) {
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
	
}
