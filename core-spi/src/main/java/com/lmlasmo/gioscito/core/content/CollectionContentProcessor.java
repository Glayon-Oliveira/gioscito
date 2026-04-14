package com.lmlasmo.gioscito.core.content;

import java.util.Map;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentProcessor {

	@Getter @NonNull private String name;
	@NonNull private CollectionContentParser parser;
	@NonNull private CollectionContentValidator validator;
	@NonNull private CollectionContentTransformer transformer;
	
	public Map<String, Object> process(Map<String, Object> content) {
		Map<String, Object> transformed = transformer.transformByFields(content, true);
		validator.validateByFields(content);
		transformed = transformer.transformByFields(content, false);
		
		transformed = transformer.transformByResource(content, true);
		validator.validateByResources(content);
		transformed = transformer.transformByResource(content, false);
		
		return transformed;
	}
	
}
