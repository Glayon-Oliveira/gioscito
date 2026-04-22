package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.Collection;

import com.lmlasmo.gioscito.core.util.RegistryMap;

public class FieldDataValidatorCompositeMap extends RegistryMap<String, FieldDataValidatorComposite> {

	public FieldDataValidatorCompositeMap(Collection<FieldDataValidatorComposite> values) {
		super(values, c -> c.getName());
	}

}
