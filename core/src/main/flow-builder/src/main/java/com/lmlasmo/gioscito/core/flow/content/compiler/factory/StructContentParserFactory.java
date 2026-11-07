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
		
		public ParserResult parse(Map<String, Object> mapValue) {
			Map<String, Object> resultValues = new HashMap<>();
			List<ParserError> resultErrors = new ArrayList<>();
			
			for(Entry<String, Object> ey: mapValue.entrySet()) {
				String key = ey.getKey();
				Object value = ey.getValue();
				
				FieldContentParser parser = parsers.get(key);
				
				if(parser == null) {
					resultValues.put(key, value);
				}else {
					ParserResult result = parser.parse(value);
					
					if(result.isSucessful()) {
						resultValues.put(key, result.getValue());
					}else {
						for(ParserError error: result.getErrors()) {
							String name = String.join(".", fieldName, error.getField());
							
							resultErrors.add(new ParserError(name, error.getMessage()));
						}
					}
				}
			}
			
			return (resultErrors.isEmpty()) 
					? ParserResult.ok(resultValues)
					: ParserResult.fail(resultErrors);
		}
		
	}
	
}
