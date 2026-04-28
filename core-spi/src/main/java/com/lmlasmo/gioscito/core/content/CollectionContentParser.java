package com.lmlasmo.gioscito.core.content;

import java.util.Map.Entry;

import com.lmlasmo.gioscito.core.content.model.FieldContentParser;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentParser {

	@NonNull private FieldContentParserMap parserMap;
	
	public Content parse(Content content) {
		Content.ReBuilder rebuilder = content.builder();
		
		for(Entry<String, Object> ey: content.toMap().entrySet()) {
			FieldContentParser parser = parserMap.get(ey.getKey());
			
			rebuilder.replace(ey.getKey(), parser.parse(ey.getValue()));
		}
		
		return rebuilder.build();
	}
	
}
