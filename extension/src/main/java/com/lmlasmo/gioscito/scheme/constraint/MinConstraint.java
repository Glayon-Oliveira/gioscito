package com.lmlasmo.gioscito.scheme.constraint;

import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class MinConstraint implements FieldConstraint {
	
	private final String name = "min";
	
	@NonNull private Number value;
	
}
