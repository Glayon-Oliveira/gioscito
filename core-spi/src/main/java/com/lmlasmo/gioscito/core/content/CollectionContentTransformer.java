package com.lmlasmo.gioscito.core.content;

import java.util.Map.Entry;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.model.AttributeContentTransformer;
import com.lmlasmo.gioscito.core.content.model.ResourceContentTransformer;
import com.lmlasmo.gioscito.core.util.PreValidator;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentTransformer {

	@Getter @NonNull private String name;
	
	@NonNull private FieldContentTransformerCompositeMap fieldTransformers;
	@NonNull private Set<ResourceContentTransformer> resourceTransformers;
	@NonNull private Set<AttributeContentTransformer> attributeTransformers;
	
	public Content transformByFields(Content content, boolean isPreValidator) {
		Content.ReBuilder rebuilder = content.builder();
		
		for(Entry<String, Object> entry: content.toMap().entrySet()) {
			String key = entry.getKey();
			Object value = entry.getValue();
			
			FieldContentTransformerComposite transformer = fieldTransformers.get(key);
			
			if(transformer == null || transformer.isEmpty()) {
				continue;
			}
			
			rebuilder.replace(key, transformer.transformer(value, isPreValidator));
		}
		
		return rebuilder.build();
	}
	
	public Content transformByResource(Content content, boolean isPreValidator) {
		for(ResourceContentTransformer transformer: resourceTransformers) {
			if(isPreValidator) {
				if(transformer.getClass().isAnnotationPresent(PreValidator.class)) {
					content = transformer.transform(content);
				}
			}else {
				content = transformer.transform(content);
			}
		}
		
		return content;
	}
	
	public Content transformerByAttributes(Content content, boolean isPreValidator) {
		for(AttributeContentTransformer transformer: attributeTransformers) {
			if(isPreValidator) {
				if(transformer.getClass().isAnnotationPresent(PreValidator.class)) {
					content = transformer.transform(content);
				}
			}else {
				content = transformer.transform(content);
			}
		}
		
		return content;
	}
	
}
