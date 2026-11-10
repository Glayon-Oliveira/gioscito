package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnCreate;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnDelete;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnFind;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnUpdate;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class HooksResolver {

	@NonNull private HookFactoryRegistry registry;
	
	public HooksResolver(@NonNull GioscitoContext context) {
		this.registry = context.getHookFactoryRegistry();
	}
	
	public Set<OnCreate> resolveOnCreate(CollectionSchema collection) {
		return registry.getOnCreate()
				.stream()
				.filter(f -> f.supports(collection))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	public Set<OnFind> resolveOnFind(CollectionSchema collection) {
		return registry.getOnFind()
				.stream()
				.filter(f -> f.supports(collection))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	public Set<OnUpdate> resolveOnUpdate(CollectionSchema collection) {
		return registry.getOnUpdate()
				.stream()
				.filter(f -> f.supports(collection))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	public Set<OnDelete> resolveOnDelete(CollectionSchema collection) {
		return registry.getOnDelete()
				.stream()
				.filter(f -> f.supports(collection))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
}
