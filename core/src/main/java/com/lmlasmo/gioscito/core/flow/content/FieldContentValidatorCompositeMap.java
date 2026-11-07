package com.lmlasmo.gioscito.core.flow.content;

import java.util.Set;

import com.lmlasmo.gioscito.core.util.RegistryMap;

public class FieldContentValidatorCompositeMap extends RegistryMap<String, FieldContentValidatorComposite> {
	
	public FieldContentValidatorCompositeMap(Set<FieldContentValidatorComposite> validators) {
		super(validators, v -> v.getName());
	}
	
}
