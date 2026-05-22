package com.lmlasmo.gioscito.core.content.compiler.factory.inner;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArrayContentInnerParserFactory {

	public static FieldContentParser create(FieldScheme field, Function<FieldScheme, FieldContentParser> innerParserResolver) {
		if(field.getType() instanceof ArrayType arrayType) {
			FieldType subType = arrayType.getSubType();
			
			FieldScheme innerField = new FieldScheme(
					arrayType.getName(),
					subType,
					field.getProperties(),
					field.getConstraints()
					);
			
			FieldContentParser parser = FieldContentInnerParserFactory.create(innerField, innerParserResolver);
			
			if(parser == null) return null;
			
			return new ArrayContentParser(field.getName(), parser);
		}
		
		throw new IllegalArgumentException("The field must has array type");
	}
	
	@RequiredArgsConstructor
	public static class ArrayContentParser implements FieldContentParser {
		
		@NonNull private String fieldName;
		@NonNull private FieldContentParser parser;

		@Override
		public ParserResult parse(Object value) {
			if(value == null) return ParserResult.ok(value);
			
			List<Object> resultValues = new ArrayList<>();
			List<ParserError> resultErrors = new ArrayList<>();
			
			if(value instanceof Collection<?> array) {
				int index = 0;
				
				for(Object item: array) {
					ParserResult result = parser.parse(item);
					
					if(result.isSucessful()) {
						resultValues.add(result.getValue());
					}else {
						for(ParserError error: result.getErrors()) {
							String indexedFieldName = fieldName + "[" + index + "]";
							String subFieldName = error.getField();							
							
							String errorName = (subFieldName.startsWith(fieldName))
									? subFieldName.replaceFirst(fieldName, indexedFieldName)
									: indexedFieldName;
							
							resultErrors.add(new ParserError(errorName, error.getMessage()));
						}
					}
					
					index++;
				}
			}else {
				ParserError error = new ParserError(fieldName, "The array type was expected");
				return ParserResult.fail(error);
			}
			
			return (resultErrors.isEmpty()) 
					? ParserResult.ok(resultValues)
					: ParserResult.fail(resultErrors);
		}
		
	}
	
}
