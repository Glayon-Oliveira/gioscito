package com.lmlasmo.gioscito.core.flow.content;

import java.util.Collections;
import java.util.Map.Entry;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.util.PreValidator;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentTransformer {

	@Getter @NonNull private String name;
	
	@NonNull private FieldContentTransformerCompositeMap fieldTransformers;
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
	
	public UpdateContent transformByFields(UpdateContent content, boolean isPreValidator) {
		SetterUpdateContent setter = content.getSetter();
		
		for(Entry<String, SetterElement> entry: Collections.unmodifiableSet(setter.entrySet())) {
			String key = entry.getKey();
			SetterElement element = entry.getValue();
			
			FieldContentTransformerComposite transformer = fieldTransformers.get(key);
			
			if(transformer == null || transformer.isEmpty()) {
				continue;
			}
			
			element = transformer.transformer(element, isPreValidator);
			
			setter.put(key, element);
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
	
	public UpdateContent transformerByAttributes(UpdateContent content, boolean isPreValidator) {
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
