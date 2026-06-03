package com.lmlasmo.gioscito.core.content.compiler.factory.inner;

import com.lmlasmo.gioscito.core.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentTransformerFactory;
import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentValidatorFactory;
import com.lmlasmo.gioscito.core.content.compiler.factory.ContentInnerSupport.ContentInnerOption;
import com.lmlasmo.gioscito.core.content.model.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FieldContentInnerFactory {
	
	public static FieldPropertyContentValidator create(FieldScheme field, PropertyContentValidatorFactory factory) {
		if(field.getType() instanceof StructType) {
			return StructContentInnerValidatorFactory.create(field, factory);
		}else if(field.getType() instanceof ArrayType) {
			return ArrayContentInnerValidatorFactory.create(field, factory);
		}
		
		return (factory.supports(field) && factory.containsOption(ContentInnerOption.ON_INNER)) 
				? factory.create(field)
				: null;
	}
	
	public static FieldConstraintContentValidator create(FieldScheme field, ConstraintContentValidatorFactory factory) {
		if(field.getType() instanceof StructType) {
			return StructContentInnerValidatorFactory.create(field, factory);
		}else if(field.getType() instanceof ArrayType) {
			return ArrayContentInnerValidatorFactory.create(field, factory);
		}
		
		return (factory.supports(field) && factory.containsOption(ContentInnerOption.ON_INNER))
				? factory.create(field)
				: null;
	}
	
	public static FieldPropertyContentTransformer create(FieldScheme field, PropertyContentTransformerFactory factory) {
		if(field.getType() instanceof StructType) {
			return StructContentInnerTransformerFactory.create(field, factory);
		}else if(field.getType() instanceof ArrayType) {
			return ArrayContentInnerTransformerFactory.create(field, factory);
		}
		
		return (factory.supports(field) && factory.containsOption(ContentInnerOption.ON_INNER))
				? factory.create(field)
				: null;
	} 
	
}
