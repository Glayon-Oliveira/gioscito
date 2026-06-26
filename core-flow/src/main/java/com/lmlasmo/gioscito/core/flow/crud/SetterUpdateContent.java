package com.lmlasmo.gioscito.core.flow.crud;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.UpdateNode.ValueStore;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

public class SetterUpdateContent extends UpdateContent<Object> {

	public SetterUpdateContent(Collection<UpdateNode<Object>> nodes) {
		super(nodes);
	}

	@Override
	public SetterUpdateContent remount(Content content) {
		return remount(content, SetterUpdateContent::new);
	}
	
	public static Builder builder(String key) {
		return new Builder(key);
	}
	
	public static SetterUpdateContent empty() {
		return new SetterUpdateContent(Set.of());
	}
	
	

	@NoArgsConstructor(access = AccessLevel.PRIVATE)
	@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
	public static class Builder {

		@NonNull private String key;
		
		private Set<Builder> andBuilders = new LinkedHashSet<>();
		private Set<Builder> children = new LinkedHashSet<>();
		private ValueStore<Object> value;
		private Integer index = null;
		private boolean addition = false;
		private List<UpdateNode.NodeItem<Object>> list;
		
		public Builder child(Builder builder) {
			this.value = null;
			this.list = null;
			
			if(this.children == null) {
				this.children = new LinkedHashSet<>();
			}
			
			this.children.add(builder);
			return this;
		}
		
		public Builder value(Object value) {
			this.children = null;
			this.list = null;
			
			if(this.value == null) {
				this.value = new ValueStore<Object>(value);
			}else {
				this.value.setValue(value);
			}
			
			return this;
		}
		
		public Builder item(UpdateNode.NodeItem<Object> item) {
			this.children = null;
			this.value = null;
			this.index = null;
			this.addition = false;
			
			if(this.list == null) {
				this.list = new ArrayList<>();
			}
			
			this.list.add(item);
			
			return this;
		}
		
		public Builder items(Collection<UpdateNode.NodeItem<Object>> items) {
			this.children = null;
			this.value = null;
			this.index = null;
			this.addition = false;
			
			if(this.list == null) {
				this.list = new ArrayList<>();
			}
			
			this.list.addAll(items);
			
			return this;
		}
		
		public Builder index(Integer index) {
			if(list != null) {
				throw new IllegalArgumentException("Index cannot be used for a array node");
			}
			
			this.index = index;
			return this;
		}
		
		public Builder addition(boolean addition) {
			if(list != null) {
				throw new IllegalArgumentException("Addition cannot be used for a array node");
			}
			
			this.addition = addition;
			
			return this;
		}
		
		public Builder and(Builder builder) {
			this.andBuilders.add(builder);
			return this;
		}
		
		private Set<UpdateNode<Object>> buildNodes() {
			Set<UpdateNode<Object>> ands = this.andBuilders
					.stream()
					.map(Builder::buildNodes)
					.flatMap(Set::stream)
					.collect(Collectors.toCollection(LinkedHashSet::new));
			
			UpdateNode<Object> node = null;
			
			if(value != null) {
				node = (index == null)
						? new UpdateNode<Object>(key, value, addition)
						: new UpdateNode<Object>(key, value, index);
			}else if(children != null) {
				Set<UpdateNode<Object>> children = this.children
						.stream()
						.map(Builder::buildNodes)
						.flatMap(Set::stream)
						.collect(Collectors.toCollection(LinkedHashSet::new));
				
				node = (index == null)
						? new UpdateNode<Object>(key, children, addition)
						: new UpdateNode<Object>(key, children, index);
			}else {
				node = new UpdateNode<Object>(key, list);
			}
			
			Set<UpdateNode<Object>> nodes = new LinkedHashSet<>();
			nodes.add(node);
			nodes.addAll(ands);
			
			return nodes;
		}
		
		public SetterUpdateContent build() {
			return new SetterUpdateContent(buildNodes());
		}
		
	}
	
}
