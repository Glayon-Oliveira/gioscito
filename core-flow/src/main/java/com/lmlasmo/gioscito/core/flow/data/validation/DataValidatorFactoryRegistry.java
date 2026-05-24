package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class DataValidatorFactoryRegistry extends CloseableRegistry {

	public Set<FieldDataValidatorFactory> getFieldFactories() {
		return super.get(FieldDataValidatorFactory.class);
	}
	
	public DataValidatorFactoryRegistry addFieldFactory(FieldDataValidatorFactory factory) {
		super.add(factory, FieldDataValidatorFactory.class);
		return this;
	}
	
}
