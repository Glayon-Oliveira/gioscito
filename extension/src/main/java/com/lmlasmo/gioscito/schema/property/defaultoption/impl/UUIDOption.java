package com.lmlasmo.gioscito.schema.property.defaultoption.impl;

import java.util.UUID;
import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.schema.type.StringType;

import lombok.Getter;

@Getter
public class UUIDOption implements DefaultPropertyOption {

	private final String name = UUIDOptionParser.NAME;

	@Override
	public UnaryOperator<Object> resolveDefault(FieldSchema field) {
		FieldType type = field.getType();
		
		return value -> {
			if(value != null) return value;
			
			UUID uuidValue = UUID.randomUUID();
			
			return (type instanceof StringType) ? uuidValue.toString() : uuidValue; 
		};
	}
	
	
	public static UUIDOptionParser optionParser() {
		return new UUIDOptionParser();
	}
	
	public static UUIDOptionValidator optionValidator() {
		return new UUIDOptionValidator();
	}
	
}
