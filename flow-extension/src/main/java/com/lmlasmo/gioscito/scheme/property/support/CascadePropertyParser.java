package com.lmlasmo.gioscito.scheme.property.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructReferenceType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;
import com.lmlasmo.gioscito.scheme.property.CascadeDeleteProperty;
import com.lmlasmo.gioscito.scheme.type.CollectionReferenceType;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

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