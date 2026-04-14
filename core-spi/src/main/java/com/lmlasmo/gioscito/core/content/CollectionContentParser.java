package com.lmlasmo.gioscito.core.content;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import com.lmlasmo.gioscito.core.content.model.FieldContentParser;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentParser {

	@NonNull private FieldContentParserMap parserMap;
	
	public Map<String, Object> parse(Map<String, Object> content) {
		Map<String, Object> parsedContent = new HashMap<>();
		
		for(Entry<String, Object> ey: content.entrySet()) {
			FieldContentParser parser = parserMap.get(ey.getKey());
			
			if(parser != null) {
				Object parsedValue = parser.parse(ey.getValue());
				
				parsedContent.put(ey.getKey(), parsedValue);
			}else {
				parsedContent.put(ey.getKey(), ey.getValue());
			}
		}
		
		return content;
	}
	
}
