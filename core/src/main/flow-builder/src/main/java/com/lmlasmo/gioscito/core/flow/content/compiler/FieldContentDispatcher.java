package com.lmlasmo.gioscito.core.flow.content.compiler;

import java.util.function.Function;

import com.lmlasmo.gioscito.core.flow.content.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.flow.content.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.ArrayContentParserFactory;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.ArrayContentTransformerFactory;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.ArrayContentValidatorFactory;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.DefaultContentTransformerFactory;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.PropertyContentTransformerFactory;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.PropertyContentValidatorFactory;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.StructContentParserFactory;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.StructContentTransformerFactory;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.StructContentValidatorFactory;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.NestedContentSupport.NestedContentOption;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.NullableContentValidatorFactory;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.StructType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FieldContentDispatcher {
	
	public static FieldContentParser dispatch(FieldSchema field, Function<FieldSchema, FieldContentParser> parserResolver) {
		if(field.getType() instanceof StructType) {
			return StructContentParserFactory.create(field, parserResolver);
		}else if(field.getType() instanceof ArrayType) {
			return ArrayContentParserFactory.create(field, parserResolver);
		}
		
		return parserResolver.apply(field);
	}
	
	public static FieldPropertyContentValidator dispatch(FieldSchema field, PropertyContentValidatorFactory factory) {
		if(field.getType() instanceof StructType) {
			return StructContentValidatorFactory.create(field, factory);
		}else if(field.getType() instanceof ArrayType) {
			return ArrayContentValidatorFactory.create(field, factory);
		}else if(factory.supports(field) && factory.containsOption(NestedContentOption.ON_NESTED)) {
			return NullableContentValidatorFactory.create(field, factory);
		}
		
		return (NullableContentValidatorFactory.supports(field))
				? NullableContentValidatorFactory.create(field, (PropertyContentValidatorFactory) null)
				: null;
	}
	
	public static FieldConstraintContentValidator dispatch(FieldSchema field, ConstraintContentValidatorFactory factory) {
		if(field.getType() instanceof StructType) {
			return StructContentValidatorFactory.create(field, factory);
		}else if(field.getType() instanceof ArrayType) {
			return ArrayContentValidatorFactory.create(field, factory);
		}else if(factory.supports(field) && factory.containsOption(NestedContentOption.ON_NESTED)) {
			return NullableContentValidatorFactory.create(field, factory);
		}else if(NullableContentValidatorFactory.supports(field)) {
			return NullableContentValidatorFactory.create(field, (ConstraintContentValidatorFactory) null);
		}
		
		return null;
	}
	
	public static FieldPropertyContentTransformer dispatch(FieldSchema field, PropertyContentTransformerFactory factory) {
		if(field.getType() instanceof StructType) {
			return StructContentTransformerFactory.create(field, factory);
		}else if(field.getType() instanceof ArrayType) {
			return ArrayContentTransformerFactory.create(field, factory);
		}else if(factory.supports(field) && factory.containsOption(NestedContentOption.ON_NESTED)) {
			return DefaultContentTransformerFactory.create(field, factory);
		}else if(DefaultContentTransformerFactory.supports(field)) {
			return DefaultContentTransformerFactory.create(field, null);
		}
		
		return null;
	} 
	
}
