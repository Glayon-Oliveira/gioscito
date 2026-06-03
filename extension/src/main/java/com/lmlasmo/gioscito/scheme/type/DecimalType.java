package com.lmlasmo.gioscito.scheme.type;

import com.lmlasmo.gioscito.core.scheme.model.FieldType;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class DecimalType implements FieldType {

	private final String name = "decimal";
	
	private Integer precision;
	private Integer scale;
	
	public DecimalType(Integer precision, Integer scale) {
		this.precision = precision;
		this.scale = scale;
	}
	
}
