package com.lmlasmo.gioscito.core.schema.compiler.parser;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.ServiceLoader;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.registration.ResourceComponentParserRegistration;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public final class ResourceComponentParserRegistry extends CloseableRegistry {
	
	private LinkedHashSet<ResourcePropertyParser> originalResources = new LinkedHashSet<>();
	
	@Getter
	private Set<ResourcePropertyParser> resources = Collections.unmodifiableSet(originalResources);
	
	public ResourceComponentParserRegistry withDefault() {
		ServiceLoader.load(ResourceComponentParserRegistration.class)
		.forEach(r -> r.register(this));
		
		return this;
	}
	
	public ResourceComponentParserRegistry add(ResourcePropertyParser parser) {
		super.add(parser, this.originalResources);
		return this;
	}
	
	public ResourceComponentParserRegistry remove(Class<ResourcePropertyParser> clazz) {
		super.remove(clazz, originalResources);
		return this;
	}
	
}
