package com.lmlasmo.gioscito.schema.constraint;

import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class MinConstraint implements FieldConstraint {
	
	private final String name = "min";
	
	@NonNull private Number value;
	
}
