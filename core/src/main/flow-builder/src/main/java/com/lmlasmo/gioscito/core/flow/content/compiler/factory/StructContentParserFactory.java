package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.ParserError;
import com.lmlasmo.gioscito.core.flow.content.ParserResult;
import com.lmlasmo.gioscito.core.flow.content.compiler.FieldContentDispatcher;
import com.lmlasmo.gioscito.core.flow.content.update.MapSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.StructSchema;
import com.lmlasmo.gioscito.core.schema.StructType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StructContentParserFactory {

	public static FieldContentParser create(FieldSchema field, Function<FieldSchema, FieldContentParser> parserResolver) {
		if(field.getType() instanceof StructType structType) {
			StructSchema structSchema = structType.getStructSchema();
			
			Map<String, FieldContentParser> parsers = new HashMap<>();
			
			for(FieldSchema f: structSchema.getFields()) {
				FieldContentParser parser = FieldContentDispatcher.dispatch(f, parserResolver);
				
				if(parser == null) continue;
				
				parsers.put(f.getName(), parser);
			}
			
			return new StructContentParser(field.getName(), parsers);
		}
		
		throw new IllegalArgumentException("The field must be struct type");
	}

	@ToString
	@RequiredArgsConstructor
	public static class StructContentParser implements FieldContentParser {
		
		@NonNull private String fieldName;
		@NonNull private Map<String, FieldContentParser> parsers;

		@SuppressWarnings("unchecked")
		@Override
		public ParserResult parse(Object value) {
			if(value == null) return ParserResult.ok(value);
			
			if(value instanceof Content content) {
				return parse(content.toMap());
			}else if(value instanceof Map<?,?> map) {
				return parse((Map<String, Object>) map);
			}
			
			ParserError error = new ParserError(fieldName, "The struct type was expected");
			return ParserResult.fail(error);
		}
		
		@Override
		public ParserResult parse(@NonNull SetterElement setter) {
			if(setter instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull()) {
				return ParserResult.ok(new ValueSetterElement<>(null));
			}
			
			if(setter instanceof MapSetterElement mapSetter) {
				return parse(mapSetter);
			}
			
			ParserError error = new ParserError(fieldName, "The struct type was expected");
			return ParserResult.fail(error);
		}
		
		public ParserResult parse(Map<String, Object> map) {
			Map<String, Object> resultValues = new HashMap<>();
			
			return parse(map, resultValues);
		}
		
		public ParserResult parse(MapSetterElement mapSetter) {
			MapSetterElement resultValues = new MapSetterElement();
			
			return parse(mapSetter, resultValues);
		}
		
		@SuppressWarnings("unchecked")
		private <T> ParserResult parse(Map<String, T> map, Map<String, T> resultValues) {
			List<ParserError> resultErrors = new ArrayList<>();
			
			for(Entry<String, T> ey: map.entrySet()) {
				String key = ey.getKey();
				T element = ey.getValue();
				
				FieldContentParser parser = parsers.get(key);
				
				ParserResult result = null;
				
				if(parser == null) {
					resultValues.put(key, element);
				}else if(element instanceof SetterElement setter) {
					result = parser.parse(setter);
				}else {
					result = parser.parse(element);
				}
				
				if(result != null && result.isSucessful()) {
					resultValues.put(key, (T) result.getValue());
				}else {
					for(ParserError error: result.getErrors()) {
						String name = String.join(".", fieldName, error.getField());
						
						resultErrors.add(new ParserError(name, error.getMessage()));
					}
				}
			}
			
			return (resultErrors.isEmpty()) 
					? ParserResult.ok(resultValues)
					: ParserResult.fail(resultErrors);
		}
		
	}
	
}
