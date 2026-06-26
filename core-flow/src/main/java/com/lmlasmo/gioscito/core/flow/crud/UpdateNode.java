package com.lmlasmo.gioscito.core.flow.crud;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@ToString(doNotUseGetters = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class UpdateNode<T> {

	@NonNull
	@Getter
	@EqualsAndHashCode.Include
	private String key;
	
	@Getter
	@EqualsAndHashCode.Include
	private Integer index;
	
	@Getter
	@EqualsAndHashCode.Include
	private boolean addition = false;
	
	@Getter
	private ValueStore<T> value;
	
	private Set<UpdateNode<T>> children;
	
	@Getter
	private List<NodeItem<T>> list;
	
	@ToString.Exclude
	@Getter
	private UpdateNode<T> parent = null;
	
	public UpdateNode(String key, @NonNull ValueStore<T> value) {
		this(key);
		this.value = value;
	}
	
	public UpdateNode(String key, ValueStore<T> value, int index) {
		this(key, value);
		this.index = index;
	}
	
	public UpdateNode(String key, ValueStore<T> value, boolean addition) {
		this(key, value);
		this.addition = addition;
	}
	
	public UpdateNode(String key, @NonNull Collection<UpdateNode<T>> children) {
		this(key);
		this.children = new LinkedHashSet<>(children);
		
		children.forEach(un -> un.parent = this);
		
		fixConflicts(this.children);
	}
	
	public UpdateNode(String key, @NonNull List<NodeItem<T>> list) {
		this(key);
		this.list = new ArrayList<>(list);
		
		list.forEach(item -> {
			item.parent = this;
			
			if(item.hasNodes()) {
				item.getNodes()
				.forEach(i -> i.parent = this);
			}
		});
	}
	
	public UpdateNode(String key, Collection<UpdateNode<T>> children, int index) {
		this(key, children);
		this.index = index;
	}
	
	public UpdateNode(String key, Collection<UpdateNode<T>> children, boolean addition) {
		this(key, children);
		this.addition = addition;
	}
	
	public Set<UpdateNode<T>> getChildren() {
		return Collections.unmodifiableSet(this.children);
	}
	
	public boolean hasValue() {
		return value != null;
	}
	
	public boolean hasChidren() {
		return children != null;
	}
	
	public boolean hasParent() {
		return parent != null;
	}
	
	public boolean isArray() {
		return list != null;
	}
	
	public void addChild(UpdateNode<T> child) {
		this.children.add(child);
		child.parent = this;
		fixConflicts(this.children);
	}
	
	public void removeChild(UpdateNode<T> node) {
		this.children.remove(node);
		node.parent = null;
	}
	
	public void removeChild(String key) {
		this.children.removeIf(un -> {
			boolean is = un.key.equals(key);
			
			if(is) un.parent = null;
			
			return is;
		});
	}
	
	public void removeChild(String key, int limit) {
		AtomicInteger cc = new AtomicInteger(0);
		
		this.children.removeIf(un -> {
			if(un.key.equals(key) && cc.get() <= limit) {
				cc.incrementAndGet();
				un.parent = null;
				return true;
			}
			
			return false;
		});
	}
	
	public UpdateNode<T> remountWithChidren(Set<UpdateNode<T>> chidren) {
		this.value = null;
		
		chidren.forEach(un -> un.parent = this);
		
		return this;
	}
	
	public boolean equal(UpdateNode<T> node) {
	    if (node == null) {
	        return false;
	    }

	    if (!Objects.equals(key, node.key)) {
	        return false;
	    }

	    boolean thisGeneric = index == null && !addition;
	    boolean otherGeneric = node.index == null && !node.addition;

	    if (thisGeneric || otherGeneric) {
	        return true;
	    }

	    if (index != null && node.index != null) {
	        return Objects.equals(index, node.index);
	    }

	    return false;
	}
	
	public static <T> void fixConflicts(Set<UpdateNode<T>> nodes) {
		for(UpdateNode<T> node1: new HashSet<>(nodes)) {
			for(UpdateNode<T> node2: nodes) {
				if(!node1.equals(node2) && node1.equal(node2)) {
					nodes.remove(node1);
				}
			}
		}
	}
	
	@Getter
	@Setter
	@ToString
	@EqualsAndHashCode
	@AllArgsConstructor
	public static class ValueStore<T> {
		
		private T value;
		
		public boolean isArray() {
			return value instanceof Collection<?>;
		}
		
		@SuppressWarnings("unchecked")
		public Collection<T> getArray() {
			return (Collection<T>) value;
		}
		
	}
	
	@Getter
	@ToString
	public static class NodeItem<T> {

		private ValueStore<T> value;
		
		private Set<UpdateNode<T>> nodes;
		
		@ToString.Exclude
		private UpdateNode<T> parent = null;
		
		public NodeItem(ValueStore<T> value) {
			this.value = value;
		}
		
		public NodeItem(Set<UpdateNode<T>> nodes) {
			this.nodes = nodes;
		}

		public boolean hasValue() {
			return value != null;
		}
		
		public boolean hasNodes() {
			return nodes != null;
		}
		
		public boolean hasParent() {
			return parent != null;
		}
		
		public NodeItem<T> remount(Set<UpdateNode<T>> nodes) {
			this.value = null;
			this.nodes = nodes;
			
			return this;
		}
		
	}
	
}
