package com.lmlasmo.gioscito.scheme.constraint;

import java.time.temporal.Temporal;

import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class FutureConstraint implements FieldConstraint {

	private final String name = "future";
	
	private Temporal value;
	
}
