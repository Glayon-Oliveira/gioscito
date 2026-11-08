package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.ParserError;
import com.lmlasmo.gioscito.core.flow.content.ParserResult;
import com.lmlasmo.gioscito.core.flow.content.compiler.FieldContentDispatcher;
import com.lmlasmo.gioscito.core.flow.content.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.PrimarySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;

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
		
		@Override
		public ParserResult parse(SetterElement setter) {
			if(setter instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull()) {
				return ParserResult.ok(valueSetter);
			}
			
			ArraySetterElement resultValues = new ArraySetterElement();
			List<ParserError> resultErrors = new ArrayList<>();
			
			if(setter instanceof ArraySetterElement arraySetter) {
				int index = 0;
				
				for(PrimarySetterElement item: arraySetter) {
					int tempIndex = index;
					
					parse(
						item,
						resultValues,
						resultErrors,
						(err, field) -> fieldName + "[" + tempIndex + "]"
						);
					
					index++;
				}
			}else if(setter instanceof IndexSetterElement indexSetter){
				parse(
					indexSetter.getSubElement(),
					resultValues,
					resultErrors,
					(err, field) -> fieldName + "[" + indexSetter.getIndex() + "]"
					);
				
				return ParserResult.ok(new IndexSetterElement(
						indexSetter.getIndex(),
						(PrimarySetterElement) resultValues.get(0))
						);
			}else if(setter instanceof AppendSetterElement appendSetter){
				parse(
						appendSetter.getSubElement(),
					resultValues,
					resultErrors,
					(err, field) -> fieldName + "[+]"
					);
				
				return ParserResult.ok(new AppendSetterElement(
						(PrimarySetterElement) resultValues.get(0))
						);
			}else if(setter instanceof ValueSetterElement valueSetter && valueSetter.isNotNull()) {
				ParserError error = new ParserError(fieldName, "The array type, index or append operators was expected");
				return ParserResult.fail(error);
			}
			
			return (resultErrors.isEmpty()) 
					? ParserResult.ok(resultValues)
					: ParserResult.fail(resultErrors);
		}
		
		private void parse(PrimarySetterElement setter, List<PrimarySetterElement> resultValues,
				List<ParserError> resultErrors, BiFunction<ParserError, String, String> indexedFieldNameFunc) {
			
			ParserResult result = parser.parse(setter);
			
			if(result.isSucessful()) {
				resultValues.add((PrimarySetterElement) result.getValue());
			}else {
				for(ParserError error: result.getErrors()) {
					String indexedFieldName = indexedFieldNameFunc.apply(error, fieldName);
					String subFieldName = error.getField();							
					
					String errorName = (subFieldName.startsWith(fieldName))
							? subFieldName.replaceFirst(fieldName, indexedFieldName)
							: indexedFieldName;
					
					resultErrors.add(new ParserError(errorName, error.getMessage()));
				}
			}
		}
		
	}
	
}
