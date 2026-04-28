package com.lmlasmo.gioscito.core.content.compiler.factory;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.ServiceLoader;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.registration.FieldContentParserRegistration;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class FieldContentParserFactoryRegistry extends CloseableRegistry {

	private LinkedHashSet<FieldContentParserFactory> originalFactories = new LinkedHashSet<>();
	
	@Getter
	private Set<FieldContentParserFactory> factories = Collections.unmodifiableSet(originalFactories);
	
	public FieldContentParserFactoryRegistry withDefault() {
		ServiceLoader.load(FieldContentParserRegistration.class)
		.forEach(r -> r.register(this));
		
		return this;
	}
	
	public FieldContentParserFactoryRegistry add(FieldContentParserFactory factory) {
		super.add(factory, originalFactories);
		
		return this;
	}
	
	public FieldContentParserFactoryRegistry remove(Class<FieldContentParserFactory> clazz) {
		super.remove(clazz, originalFactories);
		return this;
	}
	
}
