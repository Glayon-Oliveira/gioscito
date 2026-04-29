package com.lmlasmo.gioscito.core.content;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentParser {

	@NonNull private FieldContentParserMap parserMap;
	
	public Content parse(Content content) {
		Content.ReBuilder rebuilder = content.builder();
		Map<String, Set<ParserError>> fieldsErrors = new HashMap<>();
		
		for(Entry<String, Object> ey: content.toMap().entrySet()) {
			FieldContentParser parser = parserMap.get(ey.getKey());
			
			if(parser == null) continue;
			
			ParserResult result = parser.parse(ey.getValue());
			
			if(!result.isSucessful()) {
				fieldsErrors.put(ey.getKey(), result.getErrors());
			}else {
				rebuilder.replace(ey.getKey(), result.getValue());
			}
		}
		
		if(!fieldsErrors.isEmpty()) {
			throw new CollectionContentParserException(fieldsErrors);
		}
		
		return rebuilder.build();
	}
	
}
