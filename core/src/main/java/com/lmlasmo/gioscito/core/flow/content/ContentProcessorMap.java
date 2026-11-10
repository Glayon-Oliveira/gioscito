package com.lmlasmo.gioscito.core.flow.content;

import java.util.Collection;

import com.lmlasmo.gioscito.core.util.RegistryMap;

public class ContentProcessorMap extends RegistryMap<String, ContentProcessor> {
	
	public ContentProcessorMap(Collection<ContentProcessor> processors) {
		super(processors, p -> p.getName());
	}
	
}
