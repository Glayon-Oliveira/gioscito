package com.lmlasmo.gioscito.schema.constraint;

import com.lmlasmo.gioscito.core.schema.FieldConstraint;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UniqueConstraint implements FieldConstraint {

	private final String name = "unique";
	
	private String path;
	
}
