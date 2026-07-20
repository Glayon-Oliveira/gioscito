package com.lmlasmo.gioscito.scheme.property.support;

import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructReferenceType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;
import com.lmlasmo.gioscito.scheme.property.ReadonlyProperty;
import com.lmlasmo.gioscito.scheme.property.ReadonlyProperty.OnUpdateOperation;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

public class ReadonlyPropertyParser implements FieldPropertyParser {

	@Override
	public boolean matcher(String key) {
		return key.equals("readonly");
	}

	@Override
	public FieldPropertyParserResult<? extends FieldProperty> parse(Object value) {
		OnUpdateOperation operation = OnUpdateOperation.PRESERVE;
		
		if(value != null) {
			try {
				operation = OnUpdateOperation.valueOf(value.toString().toUpperCase());
			} catch (Exception e) {
				return ResultErrorHelper.mountPropertyError("Readonly", "It accept only 'PRESERVE' (default) and ENSURE values.");
			}
		}
		
		return new FieldPropertyParserResult<>(new ReadonlyProperty(operation));
	}

	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of();
	}
	
	@Override
	public Set<Class<? extends FieldType>> rejectedTypes() {
		return Set.of(
				ArrayType.class,
				StructType.class,
				StructReferenceType.class
				);
	}
	
}