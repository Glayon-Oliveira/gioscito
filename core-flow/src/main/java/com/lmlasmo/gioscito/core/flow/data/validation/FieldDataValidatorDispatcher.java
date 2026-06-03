package com.lmlasmo.gioscito.core.flow.data.validation;

import com.lmlasmo.gioscito.core.content.compiler.factory.NestedContentSupport.NestedContentOption;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FieldDataValidatorDispatcher {

	public static FieldDataValidator dispatch(FieldSchema field, FieldDataValidatorFactory factory) {
		if(field.getType() instanceof StructType) {
			return StructDataValidatorFactory.create(field, factory);
		}else if(field.getType() instanceof ArrayType) {
			return ArrayDataValidatorFactory.create(field, factory);
		}
		
		return (factory.supports(field) && factory.containsOption(NestedContentOption.ON_NESTED))
				? factory.create(field)
				: null;
	}
	
}
