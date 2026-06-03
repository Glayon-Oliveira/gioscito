package com.lmlasmo.gioscito.core.flow.data.validation.inner;

import com.lmlasmo.gioscito.core.content.compiler.factory.ContentInnerSupport.ContentInnerOption;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidator;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidatorFactory;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FieldDataInnerValidatorFactory {

	public static FieldDataValidator create(FieldScheme field, FieldDataValidatorFactory factory) {
		if(field.getType() instanceof StructType) {
			return StructDataInnerValidatorFactory.create(field, factory);
		}else if(field.getType() instanceof ArrayType) {
			return ArrayDataInnerValidatorFactory.create(field, factory);
		}
		
		return (factory.supports(field) && factory.containsOption(ContentInnerOption.ON_INNER))
				? factory.create(field)
				: null;
	}
	
}
