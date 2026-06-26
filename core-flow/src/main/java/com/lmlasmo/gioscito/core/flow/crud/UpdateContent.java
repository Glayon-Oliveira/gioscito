package com.lmlasmo.gioscito.core.flow.crud;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.UpdateNode.NodeItem;
import com.lmlasmo.gioscito.core.flow.crud.UpdateNode.ValueStore;

import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

@ToString
@Getter
public abstract class UpdateContent<T> {

	private Set<UpdateNode<T>> nodes;
	
	public UpdateContent(@NonNull Collection<UpdateNode<T>> nodes) {
		this.nodes = new LinkedHashSet<>(nodes);
		UpdateNode.fixConflicts(this.nodes);
	}
	
	public Content toContent() {
		return toContent(nodes);
	}
	
	public abstract UpdateContent<T> remount(Content content);
	
	<R extends UpdateContent<T>> R remount(Content content, Function<Set<UpdateNode<T>>, R> func) {
		Set<UpdateNode<T>> nodes = remount(this.nodes, content);
		
		return func.apply(nodes);
	}
	
	public Set<String> extractKeys(boolean includeArrayDenotation) {
		return extractKeys(this.nodes, includeArrayDenotation);
	}
	
	public Map<String, Object> extractPathUpdate() {
		Map<String, Object> pathUpdate = new HashMap<>();
		
		Set<String> keys = extractKeys(true);
		
		for(String key: keys) {
			String[] parts = key.split("\\.");
			
			if(parts.length == 1) {
				String cleanedKey = key.replaceAll("\\[.*?\\]", "");
				
				UpdateNode<T> node = getNodes()
						.stream()
						.filter(n -> n.getKey().equals(cleanedKey))
						.findFirst()
						.get();
				
				if(node.hasValue()) {
					pathUpdate.put(key, node.getValue().getValue());
				}
				
				continue;
			}
			
			String currentPath = "";
			UpdateNode<T> currentChild = null;
			
			for(int cc = 0; cc < parts.length; cc++) {
				String currentKey = parts[cc];
				String cleanedKey = currentKey.replaceAll("\\[.*?\\]", "");
				
				currentPath += currentKey;
				
				Function<Set<UpdateNode<T>>, UpdateNode<T>> find = nodes -> {
					return nodes.stream()
					.filter(n -> n.getKey().equals(cleanedKey))
					.findFirst()
					.orElse(null);
				};
				
				if(currentChild == null) {
					currentChild = find.apply(this.nodes);
				}else if(currentChild.hasChidren()) {
					if(currentChild.isArray()) {
						Collection<?> values = toContent()
								.toMap()
								.values();
						
						pathUpdate.put(currentPath, values);
					}else {
						currentChild = find.apply(currentChild.getChildren());
					}
				}else if(currentChild.hasValue()) {
					pathUpdate.put(currentPath, currentChild.getValue().getValue());
				}
			}
		}
		
		return pathUpdate;
	}
	
	private Set<String> extractKeys(Collection<UpdateNode<T>> nodes, boolean includeArrayDenotation) {
		Set<String> keys = new HashSet<>();
		
		for(UpdateNode<T> node: nodes) {
			String key = includeArrayDenotation ? getKeyWithArrayDenotation(node) : node.getKey();
					
			if(node.hasChidren()) {
				extractKeys(node.getChildren(), includeArrayDenotation)
				.stream()
				.map(k -> {
					if(k.contains(".")) {
						k = k.substring(k.indexOf(".")+1);
					}
					
					return String.join(".", key, k);
				})
				.forEach(keys::add);
			}else if(node.isArray()) {
				node.getList()
				.stream()
				.filter(NodeItem::hasNodes)
				.map(NodeItem::getNodes)
				.flatMap(ns -> extractKeys(ns, includeArrayDenotation).stream())
				.forEach(keys::add);
			}else {
				keys.add(key);
			}
		}
		
		return keys.stream()
				.filter(k -> {
					return keys.stream()
							.filter(k2 -> !k2.equals(k))
							.noneMatch(kq -> kq.startsWith(k));
				})
				.map(k -> {
					String key = k;
					
					int firstPoint = k.indexOf("[+]");
					int lastPoint = k.lastIndexOf("[+]");
					
					if(firstPoint < lastPoint) {
						String firstPart = k.substring(0, lastPoint);
						String lastPart = k.substring(lastPoint);
						
						lastPart = lastPart.replace("[+]", "");
						
						key = firstPart + lastPart;
					}
					
					return key;
				})
				.collect(Collectors.toSet());
	}
	
	private String getKeyWithArrayDenotation(UpdateNode<T> node) {
		String key = node.getKey();
		
		if(node.getIndex() != null) {
			key += "["+node.getIndex()+"]";
		}else if(node.isAddition()) {
			key += "[+]";
		}
		
		if(node.isArray()) {
			key += "[]";
		}
		
		return key;
	}
	
	@SuppressWarnings("unchecked")
	private Set<UpdateNode<T>> remount(Set<UpdateNode<T>> nodes, Content content) {
		Set<UpdateNode<T>> resultNodes = new LinkedHashSet<>();
		
		for(UpdateNode<T> node: nodes) {
			String key = node.getKey();
			
			Object value = content.getValue(key);
			
			ValueStore<T> valueStore = null;
			Set<UpdateNode<T>> resultChildren = null;
			Integer index = node.getIndex();
			boolean addition = node.isAddition();
			
			if(node.hasValue()) {
				if(value instanceof Collection collection && !node.getValue().isArray() && !addition && index == null) {
					if(collection.size() == 1) {
						value = collection.iterator().next();
					}else if(collection.isEmpty()) {
						continue;
					}
				}
				
				valueStore = new ValueStore<T>((T) value);
			}else if(node.hasChidren()) {
				Content innerContent = null;
				
				if(value instanceof Collection collection && (node.getIndex() != null || node.isAddition())) {
					if(collection.isEmpty()) continue;
					
					value = collection.iterator().next();
				}
				
				if(value instanceof Content c) {
					innerContent = c;
				}else if(value instanceof Map<?,?> map) {
					innerContent = new Content((Map<String, Object>) map);
				}
				
				if(content != null) {
					resultChildren = remount(node.getChildren(), innerContent);
				}
			}else {
				continue;
			}
			
			UpdateNode<T> newNode = null;
			
			if(valueStore != null) {
				newNode = index == null
						? new UpdateNode<>(key, new ValueStore<T>((T) value))
						: new UpdateNode<>(key, new ValueStore<T>((T) value), index);
				
				resultNodes.add(newNode);
			}else if(resultChildren != null) {
				newNode = index == null
						? new UpdateNode<>(key, new ValueStore<T>((T) value))
						: new UpdateNode<>(key, new ValueStore<T>((T) value), index);
			}
			
			if(newNode != null) resultNodes.add(newNode);
		}
		
		return resultNodes;
	}
	
	private Content toContent(Set<UpdateNode<T>> nodes) {
		Map<String, Object> contentMap = new HashMap<>();
		
		for(UpdateNode<T> node: nodes) {
			String key = node.getKey();
			
			if(node.hasValue()) {
				if(node.isAddition() || node.getIndex() != null) {
					List<Object> list = new ArrayList<>();
					list.add(node.getValue().getValue());
					contentMap.put(key, list);
				}else {
					contentMap.put(key, node.getValue().getValue());
				}
			}else if(node.hasChidren()) {
				Content innerContent = toContent(node.getChildren());
				
				if(node.isAddition() || node.getIndex() != null) {
					List<Object> list = new ArrayList<>();
					
					list.add(innerContent.toMap());
					contentMap.put(key, list);
				}else {
					contentMap.put(key, innerContent.toMap());
				}
			}else if(node.isArray()) {
				List<Object> values = new ArrayList<>();
				
				node.getList().stream()
				.filter(NodeItem::hasNodes)
				.map(NodeItem::getNodes)
				.map(n -> toContent(n).toMap())
				.forEach(values::add);
				
				node.getList().stream()
				.filter(NodeItem::hasValue)
				.map(ni -> ni.getValue().getValue())
				.forEach(values::add);
				
				contentMap.put(key, values);
			}
		}
		
		return new Content(contentMap);
	}
	
}
