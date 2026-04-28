package com.lmlasmo.gioscito.core.content;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentProcessor {

	@Getter @NonNull private String name;
	@NonNull private CollectionContentParser parser;
	@NonNull private CollectionContentValidator validator;
	@NonNull private CollectionContentTransformer transformer;
	
	public Content process(Content content) {
		Content transformed = transformer.transformByFields(content, true);
		validator.validateByFields(content);
		transformed = transformer.transformByFields(content, false);
		
		transformed = transformer.transformByResource(content, true);
		transformed = transformer.transformerByAttributes(content, true);
		validator.validateByAttributes(content);
		validator.validateByResources(content);
		transformed = transformer.transformByResource(content, false);
		transformed = transformer.transformerByAttributes(content, false);
		
		return transformed;
	}
	
}
