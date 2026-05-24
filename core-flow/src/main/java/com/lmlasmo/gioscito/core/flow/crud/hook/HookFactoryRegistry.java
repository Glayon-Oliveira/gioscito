package com.lmlasmo.gioscito.core.flow.crud.hook;

import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class HookFactoryRegistry extends CloseableRegistry {

	public Set<OnCreateFactory> getOnCreate() {
		return super.get(OnCreateFactory.class); 
	}
	
	public Set<OnFindFactory> getOnFind() {
		return super.get(OnFindFactory.class);
	}
	
	public Set<OnUpdateFactory> getOnUpdate() {
		return super.get(OnUpdateFactory.class);
	}
	
	public Set<OnDeleteFactory> getOnDelete() {
		return super.get(OnDeleteFactory.class);
	}
	
	public HookFactoryRegistry addCreate(OnCreateFactory factory) {
		super.add(factory, OnCreateFactory.class);
		return this;
	}
	
	public HookFactoryRegistry addFind(OnFindFactory factory) {
		super.add(factory, OnFindFactory.class);
		return this;
	}
	
	public HookFactoryRegistry addUpdate(OnUpdateFactory factory) {
		super.add(factory, OnUpdateFactory.class);
		return this;
	}
	
	public HookFactoryRegistry addDelete(OnDeleteFactory factory) {
		super.add(factory, OnDeleteFactory.class);
		return this;
	}
	
}
