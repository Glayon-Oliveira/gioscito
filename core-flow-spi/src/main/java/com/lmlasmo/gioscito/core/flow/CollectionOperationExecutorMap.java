package com.lmlasmo.gioscito.core.flow;

import java.util.Collection;

import com.lmlasmo.gioscito.core.util.RegistryMap;

public class CollectionOperationExecutorMap extends RegistryMap<String, CollectionOperationExecutor> {

	public CollectionOperationExecutorMap(Collection<CollectionOperationExecutor> values) {
		super(values, CollectionOperationExecutor::getCollectionName);
	}

}
