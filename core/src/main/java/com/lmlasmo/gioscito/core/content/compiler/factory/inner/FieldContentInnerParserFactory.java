package com.lmlasmo.gioscito.core.content.compiler.factory.inner;

import java.util.function.Function;

import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FieldContentInnerParserFactory {

	public static FieldContentParser create(FieldScheme field, Function<FieldScheme, FieldContentParser> innerParserResolver) {
		if(field.getType() instanceof StructType) {
			return StructContentInnerParserFactory.create(field, innerParserResolver);
		}else if(field.getType() instanceof ArrayType) {
			return ArrayContentInnerParserFactory.create(field, innerParserResolver);
		}
		
		return innerParserResolver.apply(field);
	}
	
}
