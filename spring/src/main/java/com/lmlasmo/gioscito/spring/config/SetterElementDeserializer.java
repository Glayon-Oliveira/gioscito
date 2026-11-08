package com.lmlasmo.gioscito.spring.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.lmlasmo.gioscito.core.flow.content.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.MapSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.PrimarySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ValueDeserializer;

public class SetterElementDeserializer extends ValueDeserializer<SetterElement> {

	@Override
	public SetterElement deserialize(JsonParser p, DeserializationContext ctxt) throws JacksonException {
		return parse(ctxt.readTree(p));
	}
	
	private SetterElement parse(JsonNode node) {
		if(node.isArray()) {
			List<PrimarySetterElement> values = new ArrayList<>();
			
			for(JsonNode item: node) {
				values.add((PrimarySetterElement) parse(item));
			}
			
			return new ArraySetterElement(values);
		}else if(node.isObject()) {
			if(node.has("$append")) {
				return new AppendSetterElement((PrimarySetterElement) parse(node.get("$append")));
			}else if(node.has("$index")) {
				return new IndexSetterElement(
						node.get("$index").asInt(),
						(PrimarySetterElement) parse(node.get("$value"))
						);
			}
			
			Map<String, SetterElement> map = new HashMap<>();
			
			node.forEachEntry((k, n) -> map.put(k, parse(n)));
			
			return new MapSetterElement(map);
		}
		
		return new ValueSetterElement<>(parseValue(node));
	}
	
	private Object parseValue(JsonNode node) {
		return switch (node.getNodeType()) {
        	case STRING -> node.asString();
        	case NUMBER -> node.numberValue();
        	case BOOLEAN -> node.asBoolean();
        	case NULL -> null;
        	default -> throw new IllegalArgumentException(
                "Unsupported value: " + node);
		};
	}

}