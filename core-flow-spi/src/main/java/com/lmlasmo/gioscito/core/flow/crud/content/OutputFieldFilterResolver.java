package com.lmlasmo.gioscito.core.flow.crud.content;

import java.util.HashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

import lombok.NonNull;

public class OutputFieldFilterResolver {
	
	private LockFieldConditionFactoryRegistry registry;
	
	public OutputFieldFilterResolver(@NonNull LockFieldConditionFactoryRegistry registry) {
		if(registry.isClosed()) throw new IllegalStateException("LockFieldConditionFactoryRegistry must be closed");
		
		this.registry = registry;
	}

	public OutputFieldFilter resolve(CollectionScheme collection) {
		Set<LockFieldCondition> conditions = new HashSet<>();
		
		for(FieldScheme field: collection.getFields()) {
			registry.getFactories().stream()
			.filter(f -> f.supports(field, collection))
			.map(f -> f.create(field, collection))
			.forEach(conditions::add);
		}
		
		return new OutputFieldFilter(conditions);
	}
	
}
