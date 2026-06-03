package com.lmlasmo.gioscito.scheme.property.defaultproperty.options;

import java.util.UUID;
import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.property.defaultproperty.DefaultPropertyOption;
import com.lmlasmo.gioscito.scheme.type.StringType;

import lombok.Getter;

@Getter
public class UUIDOption implements DefaultPropertyOption {

	private final String name = UUIDOptionSupport.OptionParser.NAME;

	@Override
	public UnaryOperator<Object> resolveDefault(FieldScheme field) {
		FieldType type = field.getType();
		
		return value -> {
			if(value != null) return value;
			
			UUID uuidValue = UUID.randomUUID();
			
			return (type instanceof StringType) ? uuidValue.toString() : uuidValue; 
		};
	}
	
}
