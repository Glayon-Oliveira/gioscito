package com.lmlasmo.gioscito.scheme.constraint;

import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class NotBlankConstraint implements FieldConstraint {
	
	private final String name = "not_blank";
	
	private boolean active;

}
