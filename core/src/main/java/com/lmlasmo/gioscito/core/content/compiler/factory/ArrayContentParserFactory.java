package com.lmlasmo.gioscito.core.content.compiler.factory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.content.compiler.FieldContentDispatcher;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArrayContentParserFactory {

	public static FieldContentParser create(FieldSchema field, Function<FieldSchema, FieldContentParser> parserResolver) {
		if(field.getType() instanceof ArrayType arrayType) {
			FieldType subType = arrayType.getSubType();
			
			FieldSchema nestedField = new FieldSchema(
					arrayType.getName(),
					subType,
					field.getProperties(),
					field.getConstraints()
					);
			
			FieldContentParser parser = FieldContentDispatcher.dispatch(nestedField, parserResolver);
			
			if(parser == null) return null;
			
			return new ArrayContentParser(field.getName(), parser);
		}
		
		throw new IllegalArgumentException("The field must has array type");
	}
	
	@ToString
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
