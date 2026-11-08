package com.lmlasmo.gioscito.spring.config;

import java.util.HashMap;
import java.util.Map;

import com.lmlasmo.gioscito.core.flow.content.update.IndexUnsetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.MapUnsetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.UnsetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueUnsetterElement;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class UnsetterElementDeserializer extends ValueDeserializer<UnsetterElement> {

	@Override
	public UnsetterElement deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
		return parse(ctxt.readTree(p));
	}
	
	private UnsetterElement parse(JsonNode node) {
		if(node.isObject()) {
			if(node.has("$index")) {
				var d = new IndexUnsetterElement(
						node.get("$index").asInt(),
						new ValueUnsetterElement(node.get("$value").requireNonNull().asBoolean())
						);
				
				return d;
			}
			
			Map<String, UnsetterElement> map = new HashMap<>();
			
			node.forEachEntry((k, n) -> {
				map.put(k, parse(n));
			});
			
			return new MapUnsetterElement(map);
		}
		
		return new ValueUnsetterElement(parseValue(node));
	}
	
	private boolean parseValue(JsonNode node) {
		return switch (node.getNodeType()) {
        	case BOOLEAN -> node.asBoolean();
        	default -> throw new IllegalArgumentException(
                "Unsupported value: " + node);
		};
	}

}