package com.lmlasmo.gioscito.core.flow.crud.content;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;

public class LockFieldConditionFactoryRegistry extends CloseableRegistry {

	private LinkedHashSet<LockFieldConditionFactory> originalFactories = new LinkedHashSet<>();
	
	@Getter
	private Set<LockFieldConditionFactory> factories = Collections.unmodifiableSet(originalFactories);
	
	public LockFieldConditionFactoryRegistry add(LockFieldConditionFactory factory) {
		super.add(factory, originalFactories);
		return this;
	}
	
}
