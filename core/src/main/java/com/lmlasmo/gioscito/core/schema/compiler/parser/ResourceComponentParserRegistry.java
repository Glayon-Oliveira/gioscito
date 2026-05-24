package com.lmlasmo.gioscito.core.schema.compiler.parser;

import java.util.ServiceLoader;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.registration.ResourceComponentParserRegistration;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public final class ResourceComponentParserRegistry extends CloseableRegistry {
	
	public Set<ResourcePropertyParser> getResources() {
		return super.get(ResourcePropertyParser.class);
	}
	
	public ResourceComponentParserRegistry withDefault() {
		ServiceLoader.load(ResourceComponentParserRegistration.class)
		.forEach(r -> r.register(this));
		
		return this;
	}
	
	public ResourceComponentParserRegistry add(ResourcePropertyParser parser) {
		super.add(parser, ResourcePropertyParser.class);
		return this;
	}
	
	public ResourceComponentParserRegistry remove(Class<ResourcePropertyParser> clazz) {
		super.remove(clazz, ResourcePropertyParser.class);
		return this;
	}
	
}
