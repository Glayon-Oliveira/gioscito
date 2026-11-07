package com.lmlasmo.gioscito.core.flow.content;

import java.util.Set;

import com.lmlasmo.gioscito.core.util.RegistryMap;

public class FieldContentTransformerCompositeMap extends RegistryMap<String, FieldContentTransformerComposite> {
	
	public FieldContentTransformerCompositeMap(Set<FieldContentTransformerComposite> transformers) {
		super(transformers, t -> t.getName());
	}
	
}
