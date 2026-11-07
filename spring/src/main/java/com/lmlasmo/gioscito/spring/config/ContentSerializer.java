package com.lmlasmo.gioscito.spring.config;

import com.lmlasmo.gioscito.core.flow.content.Content;

import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;

public class ContentSerializer extends ValueSerializer<Content> {

	@Override
	public void serialize(Content value, JsonGenerator gen, SerializationContext ctxt) {
		gen.writePOJO(value.toMap());
	}

}