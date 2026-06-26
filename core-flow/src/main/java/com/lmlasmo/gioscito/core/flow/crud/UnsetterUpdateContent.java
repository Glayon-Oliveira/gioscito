package com.lmlasmo.gioscito.core.flow.crud;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.UpdateNode.ValueStore;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

public class UnsetterUpdateContent extends UpdateContent<Boolean> {

	public UnsetterUpdateContent(Collection<UpdateNode<Boolean>> nodes) {
		super(nodes);
	}
	
	@Override
	public Map<String, Object> extractPathUpdate() {
		return super.extractPathUpdate()
				.entrySet()
				.stream()
				.filter(ey -> ey.getValue() instanceof Boolean)
				.collect(Collectors.toMap(Entry::getKey, Entry::getValue));
	}
	
	@Override
	public Content toContent() {
		return new Content(Map.of());
	}
	
	@Override
	public UnsetterUpdateContent remount(Content content) {
		return this;
	}
	
	@Override
	public Set<String> extractKeys(boolean includeArrayDenotation) {
		return super.extractKeys(includeArrayDenotation)
				.stream()
				.map(k -> k.replace("[+]", "").replace("[]", ""))
				.collect(Collectors.toSet());
	}
	
	
	
	@NoArgsConstructor(access = AccessLevel.PRIVATE)
	@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
	public static class Builder {

		@NonNull private String key;
		
		private Set<Builder> andBuilders = new LinkedHashSet<>();
		private Set<Builder> children = new LinkedHashSet<>();
		private ValueStore<Boolean> value;
		private Integer index = null;
		
		public Builder child(Builder builder) {
			this.value = null;
			
			if(this.children == null) {
				this.children = new LinkedHashSet<>();
			}
			
			this.children.add(builder);
			return this;
		}
		
		public Builder value(boolean value) {
			this.children = null;
			
			if(this.value == null) {
				this.value = new ValueStore<Boolean>(value);
			}else {
				this.value.setValue(value);
			}
			
			return this;
		}
		
		public Builder index(Integer index) {
			this.index = index;
			return this;
		}
		
		public Builder and(Builder builder) {
			this.andBuilders.add(builder);
			return this;
		}
		
		private Set<UpdateNode<Boolean>> buildNodes() {
			Set<UpdateNode<Boolean>> ands = this.andBuilders
					.stream()
					.map(Builder::buildNodes)
					.flatMap(Set::stream)
					.collect(Collectors.toCollection(LinkedHashSet::new));
			
			UpdateNode<Boolean> node = null;
			
			if(value != null) {
				node = (index == null)
						? new UpdateNode<Boolean>(key, value)
						: new UpdateNode<Boolean>(key, value, index);
			}else if(children != null) {
				Set<UpdateNode<Boolean>> children = this.children
						.stream()
						.map(Builder::buildNodes)
						.flatMap(Set::stream)
						.collect(Collectors.toCollection(LinkedHashSet::new));
				
				node = (index == null)
						? new UpdateNode<Boolean>(key, children)
						: new UpdateNode<Boolean>(key, children, index);
			}
			
			Set<UpdateNode<Boolean>> nodes = new LinkedHashSet<>();
			nodes.add(node);
			nodes.addAll(ands);
			
			return nodes;
		}
		
		public UnsetterUpdateContent build() {
			return new UnsetterUpdateContent(buildNodes());
		}
		
	}

}
