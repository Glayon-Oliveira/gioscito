package com.lmlasmo.gioscito.spring.config;

import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.UnsetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class UpdateContentDeserializer extends ValueDeserializer<UpdateContent> {

	@Override
	public UpdateContent deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
		JsonNode node = ctxt.readTree(p);
		
		SetterUpdateContent setter = new SetterUpdateContent();
		UnsetterUpdateContent unsetter = new UnsetterUpdateContent();
		
		if(node.has("$setter")) {
			setter = ctxt.readTreeAsValue(node.get("$setter"), SetterUpdateContent.class);
		}
		
		if(node.has("$unsetter")) {
			unsetter = ctxt.readTreeAsValue(node.get("$unsetter"), UnsetterUpdateContent.class);
		}
		
		return new UpdateContent(setter, unsetter);
	}

}
