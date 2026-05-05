package com.lmlasmo.gioscito.core.flow.data;

import java.util.Collection;

import com.lmlasmo.gioscito.core.util.RegistryMap;

public class PsQueryProducerMap<T extends PsQueryProducer> extends RegistryMap<String, T> {

	public PsQueryProducerMap(Collection<T> values) {
		super(values, p -> p.getCollectionName());
	}

}
