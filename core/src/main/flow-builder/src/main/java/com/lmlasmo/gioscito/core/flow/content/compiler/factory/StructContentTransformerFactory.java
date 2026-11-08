package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.content.CollectionContentTransformerException;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.flow.content.compiler.FieldContentDispatcher;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.NestedContentSupport.NestedContentOption;
import com.lmlasmo.gioscito.core.flow.content.update.MapSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.StructSchema;
import com.lmlasmo.gioscito.core.schema.StructType;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class StructContentTransformerFactory {
	
	public static FieldPropertyContentTransformer create(FieldSchema field, PropertyContentTransformerFactory factory) {
		if(field.getType() instanceof StructType structType) {
			StructSchema structSchema = structType.getStructSchema();
			
			FieldPropertyContentTransformer selfTransformer = null;
			
			if(factory.containsOption(NestedContentOption.ON_STRUCT) && factory.supports(field)) {
				selfTransformer = factory.create(field);
			}
			
			Set<FieldSchema> nestedFields = new HashSet<>();
			Map<String, FieldPropertyContentTransformer> transformers = new HashMap<>();
			
			for(FieldSchema f: structSchema.getFields()) {
				FieldPropertyContentTransformer transformer = FieldContentDispatcher.dispatch(f, factory);
				
				if(transformer == null) continue;
				
				nestedFields.add(f);
				transformers.put(f.getName(), transformer);
			}
			
			return new StructContentTransformer(field.getName(), transformers, selfTransformer);
		}
		
		throw new IllegalArgumentException("The field must be struct type");
	}

	@ToString
	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class StructContentTransformer implements FieldPropertyContentTransformer {
		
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
				transformed = transformMap(content.toMap(), new HashMap<>());
			}else if(transformed instanceof Map<?,?> map) {
				transformed = transformMap((Map<String, Object>) map, new HashMap<>());
			}
			
			return transformed;
		}
		
		@Override
		public SetterElement transform(SetterElement setter) {
			SetterElement transformed = setter;
			
			if(selfTransformer != null
				&& (transformed instanceof MapSetterElement
					|| transformed instanceof ValueSetterElement<?> valueSetter && valueSetter.isNull())) {
				
				transformed = selfTransformer.transform(transformed);
			}
			
			if(transformed instanceof MapSetterElement mapSetter) {
				transformed = (MapSetterElement) transformMap(mapSetter, null);
			}
			
			return transformed;
		}
		
		@SuppressWarnings("unchecked")
		public <T> Map<String, T> transformMap(Map<String, T> map, Map<String, T> resultMap) {
			if(resultMap == null) {
				resultMap = map;
			}
			
			for(Entry<String, T> ey: Collections.unmodifiableSet(map.entrySet())) {
				String key = ey.getKey();
				T value = ey.getValue();
				
				FieldPropertyContentTransformer transformer = transformers.get(key);
				
				if(transformer != null) {
					try {
						resultMap.put(key, (T) transformer.transform(value));
					}catch(Exception e) {
						throw new CollectionContentTransformerException("Failed in transforming of the field " + fieldName, e);
					}
				}else {
					resultMap.put(key, value);
				}
			}
			
			return resultMap;
		}
		
	}
	
}
