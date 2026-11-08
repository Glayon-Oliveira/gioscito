package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.core.schema.FieldType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DateTimeType implements FieldType {
	
	private final String name = "date_time";
	
	private DateTimeMode mode = DateTimeMode.LOCAL;
	
	public static enum DateTimeMode {
		OFFSET,
		LOCAL,
		TIMESTAMP
	}
	
}
