package com.lmlasmo.gioscito.schema.property.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldPropertyParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldPropertyParserResult;
import com.lmlasmo.gioscito.core.schema.model.FieldProperty;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.core.schema.StructReferenceType;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.schema.property.CascadeDeleteProperty;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType;
import com.lmlasmo.gioscito.schema.util.ResultErrorHelper;

public class CascadePropertyParser implements FieldPropertyParser {
		
	@Override
	public boolean matcher(String key) {
		return key.equals("cascade_delete_allow");
	}

	@Override
	public FieldPropertyParserResult<? extends FieldProperty> parse(Object value) {
		if(value == null) {
			return ResultErrorHelper.mountPropertyError("Cascade delete", "Expected a not null value");
		}
		
		if(value instanceof Boolean bool) {
			return new FieldPropertyParserResult<>(new CascadeDeleteProperty(bool));
		}
		
		String strValue = value.toString();
		
		if(strValue.equalsIgnoreCase("true") || strValue.equalsIgnoreCase("false")) {
			boolean bool = Boolean.parseBoolean(strValue);
			
			return new FieldPropertyParserResult<>(new CascadeDeleteProperty(bool));
		}
		
		return ResultErrorHelper.mountPropertyError("Cascade delete", "Expected a boolean value");
	}

	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of(CollectionReferenceType.class);
	}
	
	@Override
	public Set<Class<? extends FieldType>> rejectedTypes() {
		return Set.of(
				StructType.class,
				StructReferenceType.class
				);
	}
	
}