package com.lmlasmo.gioscito.schema.constraint;

import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;

import lombok.Getter;

@Getter
public class SizeConstraint implements FieldConstraint {

	private final String name = "size"; 
	private int min;
	private int max;
	
	public SizeConstraint(Integer min, Integer max) {
		this.min = min != null ? min : 0;
		this.max = max != null ? max : Integer.MAX_VALUE;
	}
	
}
