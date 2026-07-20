package com.lmlasmo.gioscito.scheme.constraint;

import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;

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
