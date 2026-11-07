package com.lmlasmo.gioscito.core.flow.content;

import java.util.Collection;

import com.lmlasmo.gioscito.core.util.RegistryMap;

public class CollectionContentProcessorMap extends RegistryMap<String, CollectionContentProcessor> {

	public CollectionContentProcessorMap(Collection<CollectionContentProcessor> processors) {
		super(processors, p -> p.getName());
	}
	
}
