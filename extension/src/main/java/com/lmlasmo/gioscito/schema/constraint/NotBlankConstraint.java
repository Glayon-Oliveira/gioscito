package com.lmlasmo.gioscito.schema.constraint;

import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class NotBlankConstraint implements FieldConstraint {
	
	private final String name = "not_blank";
	
	private boolean active;

}
