package com.lmlasmo.gioscito.schema.constraint;

import java.time.temporal.Temporal;

import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PastConstraint implements FieldConstraint {

	private final String name = "past";
	
	private Temporal value;
	
}
