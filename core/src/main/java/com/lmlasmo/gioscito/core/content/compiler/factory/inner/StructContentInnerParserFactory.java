package com.lmlasmo.gioscito.core.content.compiler.factory.inner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StructContentInnerParserFactory {

	public static FieldContentParser create(FieldScheme field, Function<FieldScheme, FieldContentParser> innerParserResolver) {
		if(field.getType() instanceof StructType structType) {
			StructScheme structScheme = structType.getStructScheme();
			
			Map<String, FieldContentParser> innerParsers = new HashMap<>();
			
			for(FieldScheme f: structScheme.getFields()) {
				FieldContentParser parser = FieldContentInnerParserFactory.create(f, innerParserResolver);
				
				if(parser == null) continue;
				
				innerParsers.put(f.getName(), parser);
			}
			
			return new StructContentInnerParser(field.getName(), innerParsers);
		}
		
		throw new IllegalArgumentException("The field must be struct type");
	}

	@RequiredArgsConstructor
	public static class StructContentInnerParser implements FieldContentParser {
		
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
