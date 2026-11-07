package com.lmlasmo.gioscito.spring.data;

import org.springframework.stereotype.Component;

import com.lmlasmo.gioscito.core.schema.SystemField;

import lombok.Getter;

@Getter
@Component
public class IDField extends SystemField {

	private final String name = "_id";
	
	@Override
	public Object parse(Object value) {
		if(value == null) {
			return value;
		}
		
		return value.toString();
	}

}
