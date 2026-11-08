package com.lmlasmo.gioscito.core.flow.content;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;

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
	
	public UpdateContent parse(UpdateContent content) {
		Map<String, Set<ParserError>> fieldsErrors = new HashMap<>();
		SetterUpdateContent setter = content.getSetter();
		
		for(Entry<String, SetterElement> ey: Collections.unmodifiableSet(setter.entrySet())) {
			FieldContentParser parser = parserMap.get(ey.getKey());
			
			if(parser == null) continue;
			
			ParserResult result = parser.parse(ey.getValue());
			
			if(!result.isSucessful()) {
				fieldsErrors.put(ey.getKey(), result.getErrors());
			}else {
				setter.put(ey.getKey(), (SetterElement) result.getValue());
			}
		}
		
		if(!fieldsErrors.isEmpty()) {
			throw new CollectionContentParserException(fieldsErrors);
		}
		
		return content;
	}
	
}
