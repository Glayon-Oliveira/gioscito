package com.lmlasmo.gioscito.core.flow.crud.hook;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class HookFactoryRegistry extends CloseableRegistry {

	private LinkedHashSet<OnCreateFactory> originalOnCreate = new LinkedHashSet<>();
	private LinkedHashSet<OnFindFactory> originalOnFind = new LinkedHashSet<>();
	private LinkedHashSet<OnUpdateFactory> originalOnUpdate = new LinkedHashSet<>();
	private LinkedHashSet<OnDeleteFactory> originalOnDelete = new LinkedHashSet<>();
	
	@Getter private Set<OnCreateFactory> onCreate = Collections.unmodifiableSet(originalOnCreate);
	@Getter private Set<OnFindFactory> onFind = Collections.unmodifiableSet(originalOnFind);
	@Getter private Set<OnUpdateFactory> onUpdate = Collections.unmodifiableSet(originalOnUpdate);
	@Getter private Set<OnDeleteFactory> onDelete = Collections.unmodifiableSet(originalOnDelete);
	
	public HookFactoryRegistry addCreate(OnCreateFactory factory) {
		super.add(factory, originalOnCreate);
		return this;
	}
	
	public HookFactoryRegistry addFind(OnFindFactory factory) {
		super.add(factory, originalOnFind);
		return this;
	}
	
	public HookFactoryRegistry addUpdate(OnUpdateFactory factory) {
		super.add(factory, originalOnUpdate);
		return this;
	}
	
	public HookFactoryRegistry addDelete(OnDeleteFactory factory) {
		super.add(factory, originalOnDelete);
		return this;
	}
	
}
