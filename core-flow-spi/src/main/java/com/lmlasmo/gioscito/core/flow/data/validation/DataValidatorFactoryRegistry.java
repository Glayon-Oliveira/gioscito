package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class DataValidatorFactoryRegistry extends CloseableRegistry {

	private LinkedHashSet<FieldDataValidatorFactory> originalFieldFactories = new LinkedHashSet<>();

	@Getter
	private Set<FieldDataValidatorFactory> fieldFactories = Collections.unmodifiableSet(originalFieldFactories);
	
	public DataValidatorFactoryRegistry addFieldFactory(FieldDataValidatorFactory factory) {
		super.add(factory, originalFieldFactories);
		return this;
	}
	
}
