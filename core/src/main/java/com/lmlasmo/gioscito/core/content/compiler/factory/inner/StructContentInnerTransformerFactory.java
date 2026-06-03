package com.lmlasmo.gioscito.core.content.compiler.factory.inner;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.CollectionContentTransformerException;
import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.content.compiler.factory.ContentInnerSupport.ContentInnerOption;
import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentTransformerFactory;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.StructScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class StructContentInnerTransformerFactory {
	
	public static FieldPropertyContentTransformer create(FieldScheme field, PropertyContentTransformerFactory factory) {
		if(field.getType() instanceof StructType structType) {
			StructScheme structScheme = structType.getStructScheme();
			
			FieldPropertyContentTransformer selfTransformer = null;
			
			if(factory.containsOption(ContentInnerOption.ON_STRUCT) && factory.supports(field)) {
				selfTransformer = factory.create(field);
			}
			
			Set<FieldScheme> innerFields = new HashSet<>();
			Map<String, FieldPropertyContentTransformer> innerTransformers = new HashMap<>();
			
			for(FieldScheme f: structScheme.getFields()) {
				FieldPropertyContentTransformer transformer = FieldContentInnerFactory.create(f, factory);
				
				if(transformer == null) continue;
				
				innerFields.add(f);
				innerTransformers.put(f.getName(), transformer);
			}
			
			return new StructContentInnerTransformer(field.getName(), innerTransformers, selfTransformer);
		}
		
		throw new IllegalArgumentException("The field must be struct type");
	}

	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class StructContentInnerTransformer implements FieldPropertyContentTransformer {
		
		@NonNull private String fieldName;
		@NonNull private Map<String, FieldPropertyContentTransformer> transformers;
		private FieldPropertyContentTransformer selfTransformer;

		@SuppressWarnings("unchecked")
		@Override
		public Object transform(Object value) {
			Object transformed = value;
			
			if(selfTransformer != null) {
				transformed = selfTransformer.transform(transformed);
			}
			
			if(transformed instanceof Content content) {
				transformed = transform(content.toMap());
			}else if(transformed instanceof Map<?,?> map) {
				transformed = transform((Map<String, Object>) map);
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
