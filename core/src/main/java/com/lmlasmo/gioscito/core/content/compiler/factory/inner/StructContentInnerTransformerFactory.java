package com.lmlasmo.gioscito.core.content.compiler.factory.inner;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.CollectionContentTransformerException;
import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentTransformerFactory;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class StructContentInnerTransformerFactory {
	
	public static FieldPropertyContentTransformer create(FieldScheme field, PropertyContentTransformerFactory factory) {
		if(field.getType() instanceof StructType structType) {
			StructScheme structScheme = structType.getStructScheme();
			
			Set<FieldScheme> innerFields = new HashSet<>();
			Map<String, FieldPropertyContentTransformer> innerTransformers = new HashMap<>();
			
			for(FieldScheme f: structScheme.getFields()) {
				FieldPropertyContentTransformer transformer = FieldContentInnerFactory.create(f, factory);
				
				if(transformer == null) continue;
				
				innerFields.add(f);
				innerTransformers.put(f.getName(), transformer);
			}
			
			return new StructContentInnerTransformer(field.getName(), innerTransformers);
		}
		
		throw new IllegalArgumentException("The field must be struct type");
	}

	@RequiredArgsConstructor
	public static class StructContentInnerTransformer implements FieldPropertyContentTransformer {
		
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
