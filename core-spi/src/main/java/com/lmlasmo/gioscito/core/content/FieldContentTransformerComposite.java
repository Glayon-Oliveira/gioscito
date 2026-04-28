package com.lmlasmo.gioscito.core.content;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.util.PreValidator;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldContentTransformerComposite {

	@Getter @NonNull private String name;
	@NonNull private Set<FieldPropertyContentTransformer> transformers;
	
	public Object transformer(Object value, boolean isPreValidator) {
		Object current = value;
		
		for(FieldPropertyContentTransformer transformer: transformers) {
			if(isPreValidator) {
				if(transformer.getClass().isAnnotationPresent(PreValidator.class)) {
					current = transformer.transform(current);
				}
			}else {
				current = transformer.transform(current);
			}
		}
		
		return current;
	}
	
	public boolean isEmpty() {
		return transformers.isEmpty();
	}
	
}
