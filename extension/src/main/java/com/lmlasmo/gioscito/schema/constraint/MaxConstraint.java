package com.lmlasmo.gioscito.schema.constraint;

import com.lmlasmo.gioscito.core.schema.FieldConstraint;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class MaxConstraint implements FieldConstraint {
		
	private final String name = "max";

	@NonNull private Number value;
	
}
