package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnCreate;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnDelete;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnFind;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnUpdate;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

public class HooksResolver {

	private HookFactoryRegistry registry;
	
	public HooksResolver(HookFactoryRegistry registry) {
		if(!registry.isClosed()) throw new IllegalStateException("The InteceptorFactoryRegistry must be closed");
		
		this.registry = registry;
	}
	
	public Set<OnCreate> resolveOnCreate(CollectionScheme collection) {
		return registry.getOnCreate()
				.stream()
				.filter(f -> f.supports(collection))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	public Set<OnFind> resolveOnFind(CollectionScheme collection) {
		return registry.getOnFind()
				.stream()
				.filter(f -> f.supports(collection))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	public Set<OnUpdate> resolveOnUpdate(CollectionScheme collection) {
		return registry.getOnUpdate()
				.stream()
				.filter(f -> f.supports(collection))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	public Set<OnDelete> resolveOnDelete(CollectionScheme collection) {
		return registry.getOnDelete()
				.stream()
				.filter(f -> f.supports(collection))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
}
