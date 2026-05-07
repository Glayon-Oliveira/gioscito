package com.lmlasmo.gioscito.core.content.compiler.factory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.CollectionContentTransformerException;
import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.content.compiler.FieldContentDispatcher;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class StructContentTransformerFactory {
	
	public static FieldPropertyContentTransformer create(FieldSchema field, PropertyContentTransformerFactory factory) {
		if(field.getType() instanceof StructType structType) {
			StructSchema structSchema = structType.getStructSchema();
			
			Set<FieldSchema> nestedFields = new HashSet<>();
			Map<String, FieldPropertyContentTransformer> transformers = new HashMap<>();
			
			for(FieldSchema f: structSchema.getFields()) {
				FieldPropertyContentTransformer transformer = FieldContentDispatcher.dispatch(f, factory);
				
				if(transformer == null) continue;
				
				nestedFields.add(f);
				transformers.put(f.getName(), transformer);
			}
			
			return new StructContentTransformer(field.getName(), transformers);
		}
		
		throw new IllegalArgumentException("The field must be struct type");
	}

	@RequiredArgsConstructor
	public static class StructContentTransformer implements FieldPropertyContentTransformer {
		
		@NonNull private String fieldName;
		@NonNull private Map<String, FieldPropertyContentTransformer> transformers;

		@SuppressWarnings("unchecked")
		@Override
		public Object transform(Object value) {
			Object transformed = value;
			
			if(value instanceof Content content) {
				return transform(content.toMap());
			}else if(value instanceof Map<?,?> map) {
				return transform((Map<String, Object>) map);
			}
			
			return transformed;
		}
		
		public Map<String, Object> transform(Map<String, Object> mapValue) {
			Map<String, Object> transformed = new HashMap<>();
			
			for(Entry<String, Object> ey: mapValue.entrySet()) {
				String key = ey.getKey();
				Object value = ey.getValue();
				
				FieldPropertyContentTransformer transformer = transformers.get(key);
				
				if(transformer == null) {
					transformed.put(key, value);
				}else {
					try {
						transformed.put(key, transformer.transform(value));
					}catch(Exception e) {
						throw new CollectionContentTransformerException("Failed in transforming of the field " + fieldName, e);
					}
				}
			}
			
			return transformed;
		}
		
	}
	
}
