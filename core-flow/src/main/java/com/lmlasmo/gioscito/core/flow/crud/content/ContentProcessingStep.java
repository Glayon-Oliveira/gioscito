package com.lmlasmo.gioscito.core.flow.crud.content;

import com.lmlasmo.gioscito.core.content.CollectionContentProcessor;
import com.lmlasmo.gioscito.core.content.Content;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ContentProcessingStep {

	@NonNull private CollectionContentProcessor processor;
	
	public Content process(@NonNull Content content) {
		return processor.process(content);
	}
	
}
