package com.lmlasmo.gioscito.core.content;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

import com.lmlasmo.gioscito.core.content.model.ResourceContentTransformer;
import com.lmlasmo.gioscito.core.util.PreValidator;

import java.util.Set;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentTransformer {

	@Getter @NonNull private String name;
	
	@NonNull private FieldContentTransformerCompositeMap fieldTransformers;
	@NonNull private Set<ResourceContentTransformer> resourceTransformers;
	
	public Map<String, Object> transformByFields(Map<String, Object> content, boolean isPreValidator) {
		Map<String, Object> current = new LinkedHashMap<>();
		
		for(Entry<String, Object> entry: content.entrySet()) {
			String key = entry.getKey();
			Object value = entry.getValue();
			
			FieldContentTransformerComposite transformer = fieldTransformers.get(key);
			
			if(transformer == null || transformer.isEmpty()) {
				current.put(key, value);
				continue;
			}
			
			current.put(key, transformer.transformer(value, isPreValidator));
		}
		
		return current;
	}
	
	public Map<String, Object> transformByResource(Map<String, Object> content, boolean isPreValidator) {
		Map<String, Object> current = new LinkedHashMap<>();
		
		for(ResourceContentTransformer transformer: resourceTransformers) {
			if(isPreValidator) {
				if(transformer.getClass().isAnnotationPresent(PreValidator.class)) {
					current = transformer.transform(content);
				}
			}else {
				current = transformer.transform(content);
			}
		}
		
		return current;
	}
	
}
