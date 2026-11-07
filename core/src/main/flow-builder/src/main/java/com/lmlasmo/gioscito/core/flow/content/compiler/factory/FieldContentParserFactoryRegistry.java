package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class FieldContentParserFactoryRegistry extends CloseableRegistry {

	public Set<FieldContentParserFactory> getFactories() {
		return super.get(FieldContentParserFactory.class);
	}
	
	public FieldContentParserFactoryRegistry add(FieldContentParserFactory factory) {
		super.add(factory, FieldContentParserFactory.class);
		
		return this;
	}
	
	public FieldContentParserFactoryRegistry remove(Class<FieldContentParserFactory> clazz) {
		super.remove(clazz, FieldContentParserFactory.class);
		return this;
	}
	
}
