package com.lmlasmo.gioscito.core.util;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.EqualsAndHashCode.CacheStrategy;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class CloseableRegistry {

	@Getter private boolean closed = false;
	
	private Map<Class<?>, LinkedHashSet<? extends Object>> registries = new HashMap<>();
	private Map<Class<?>, LinkedHashSet<OrderNode>> order = new HashMap<>();
	
	public void close() {
		if(closed) throw new UnsupportedOperationException("This registry already is closed");
		
		this.closed = true;
		
		sort();
	}
	
	protected <T> Set<T> get(Class<T> type) {
		if(!registries.containsKey(type)) {
			registries.put(type, new LinkedHashSet<>());
		}
		
		LinkedHashSet<T> registry = registryOf(type);
		
		return Collections.unmodifiableSet(registry);
	}
	
	@SuppressWarnings("unchecked")
	protected <T extends U, U> void add(@NonNull T entity, Class<U> registryType) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		LinkedHashSet<U> registry = registryOf(registryType);
		LinkedHashSet<OrderNode> orderNodes = orderOf(registryType);
		
		remove((Class<T>) entity.getClass(), registryType);
		
		registry.add(entity);
		
		OrderNode detachedNode = detachOrder(orderNodes, registryType);
		
		if(detachedNode != null) {
			attachDetachedNode(orderNodes, detachedNode);
		}else {
			orderNodes.add(new OrderNode(entity.getClass()));
		}
	}

	@SuppressWarnings("unchecked")
	protected <T extends U, U> void addBefore(@NonNull T entity, @NonNull Class<? extends U> target, Class<U> registryType) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		LinkedHashSet<U> registry = registryOf(registryType);
		registry.add(entity);
		
		insertBeforeOrAfterType((Class<T>)entity.getClass(), target, registryType, true);
	}
	
	@SuppressWarnings("unchecked")
	protected <T extends U, U> void addAfter(@NonNull T entity, @NonNull Class<? extends U> target, Class<U> registryType) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		LinkedHashSet<U> registry = registryOf(registryType);
		registry.add(entity);
		
		insertBeforeOrAfterType((Class<T>)entity.getClass(), target, registryType, false);
	}
	
	protected <T extends U, U> void remove(@NonNull Class<T> entityClass, Class<U> registryType) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		LinkedHashSet<U> registry = registryOf(registryType);
		
		registry.removeIf(t -> t.getClass().equals(entityClass));
	}
	
	private <T extends U, U> void insertBeforeOrAfterType(@NonNull Class<T> entityClass, @NonNull Class<? extends U> target,
			Class<U> registryType, boolean insertBefore) {
		
		LinkedHashSet<OrderNode> orderNodes = orderOf(registryType);
		
		boolean inserted = false;
		
		OrderNode detachedNode = detachOrder(orderNodes, entityClass);
		
		for(OrderNode node: orderNodes) {
			int originalHashCode = node.hashCode();
			
			insertBeforeOrAfterType(node.getChildren(), entityClass, target, detachedNode, insertBefore);
			
			inserted = (node.hashCode() != originalHashCode);
		}
		
		if(!inserted) {
			OrderNode newOrder = new OrderNode(target);
			
			if(detachedNode != null) {
				if(insertBefore) {
					OrderNode parent = detachedNode.getParent();
					newOrder.addChild(detachedNode);
					
					if(parent != null) {
						parent.addChild(newOrder);
					}else {
						orderNodes.add(newOrder);
					}
				}else {
					attachDetachedNode(orderNodes, detachedNode);
					detachedNode.addChild(newOrder);
				}
			}else if(insertBefore) {
				OrderNode newOrderParent = new OrderNode(entityClass);
				newOrderParent.addChild(newOrder);
				orderNodes.add(newOrderParent);
			}else {
				newOrder.addChild(new OrderNode(entityClass));
				orderNodes.add(newOrder);
			}
		}
	}
	
	private <T extends U, U> void insertBeforeOrAfterType(Set<OrderNode> nodes, Class<T> entityClass, Class<? extends U> target,
			OrderNode detachedNode, boolean isBefore) {
		
		if(nodes == null) return;
		
		for(OrderNode node: nodes) {
			if(node.getEntity().equals(target)) {
				OrderNode newNode = new OrderNode(entityClass);
				
				OrderNode parent = node.getParent();
				OrderNode highParent = (parent != null) ? parent.root() : parent;
				
				if(detachedNode != null) {
					newNode.addChildren(detachedNode.getChildren());
					detachedNode.getParent().addChild(newNode);
				}
				
				if(isBefore) {
					if(newNode.getParent() != null) {
						newNode.getParent().addChild(highParent);
						continue;
					}
					
					newNode.addChild(node);
					
					if(parent == null) {
						nodes.add(newNode);
					}else {
						parent.addChild(newNode);
						
						if(parent.getChildren().contains(node)) {
							parent.removeChild(node);
						}
					}
				}else {
					if(detachedNode != null) {
						OrderNode detachedHighParent = detachedNode.root();
						
						node.addChild(detachedHighParent);
					}else {
						node.addChild(new OrderNode(entityClass));
					}
				}
			}
		}
	}
	
	private <T> OrderNode detachOrder(Set<OrderNode> nodes, Class<T> entityClass) {
		for(OrderNode node: nodes) {
			if(node.getEntity().equals(entityClass)) {
				return node;
			}
			
			OrderNode order = detachOrder(node.getChildren(), entityClass);
			
			if(order != null) {
				OrderNode parent = order.getParent();
				
				if(parent != null) {
					parent.removeChild(order);
				}else {
					nodes.remove(order);
				}
				
				return order;
			}
		}
		
		return null;
	}
	
	private void attachDetachedNode(Set<OrderNode> roots, OrderNode node) {
		if(node == null) return;

		if(node.getParent() != null) {
			node.getParent().addChild(node);
		}else {
			roots.add(node);
		}
	}
	
	private void sort() {
		for(Entry<Class<?>, LinkedHashSet<?>> ey: registries.entrySet()) {
			LinkedHashSet<OrderNode> orderNodes = orderOf(ey.getKey());
			
			sortRegistry(ey.getValue(), orderNodes);
		}
	}
	
	private <T> void sortRegistry(LinkedHashSet<T> registry, LinkedHashSet<OrderNode> nodes) {
		LinkedHashSet<T> sortedRegistry = new LinkedHashSet<>();
		
		Set<OrderNode> visitedNodes = new HashSet<>();
		
		for(OrderNode node: nodes) {
			sortRegistry(registry, sortedRegistry, node, visitedNodes);
		}
		
		registry.clear();
		registry.addAll(sortedRegistry);
	}
	
	private <T> void sortRegistry(LinkedHashSet<T> registry, LinkedHashSet<T> sortedRegistry, OrderNode node, Set<OrderNode> visitedNodes) {
		appendNode(registry, sortedRegistry, node);
		
		for(OrderNode chield: node.getChildren()) {
			if(visitedNodes.contains(chield)) {
				throw new RuntimeException("Cicle: %s -> %s".formatted(node.getEntity(), chield.getEntity()));
			}
			
			appendNode(registry, sortedRegistry, chield);
			
			visitedNodes.add(chield);
			
			sortRegistry(registry, sortedRegistry, chield, visitedNodes);
		}
	}
	
	private <T> void appendNode(LinkedHashSet<T> registry, LinkedHashSet<T> sortedRegistry, OrderNode node) {
		for(T value: registry) {
			if(node.getEntity().equals(value.getClass())) {
				sortedRegistry.add(value);
			}
		}
	}
	
	@SuppressWarnings("unchecked")
	private <T> LinkedHashSet<T> registryOf(Class<T> type) {
		return (LinkedHashSet<T>) registries.computeIfAbsent(type, t -> new LinkedHashSet<>());
	}
	
	private LinkedHashSet<OrderNode> orderOf(Class<?> type) {
		return (LinkedHashSet<OrderNode>) order.computeIfAbsent(type, t -> new LinkedHashSet<>());
	}
	
	public static <C extends CloseableRegistry> void closeAllIfOpen(Collection<C> registries) {
		registries.stream()
		.filter(cr -> !cr.isClosed())
		.forEach(CloseableRegistry::close);
	}
	
	@SafeVarargs
	public static <C extends CloseableRegistry> void closeAllIfOpen(C... registries) {
		closeAllIfOpen(List.of(registries));
	}
	
	@Getter
	@EqualsAndHashCode(cacheStrategy = CacheStrategy.LAZY)
	@RequiredArgsConstructor
	private class OrderNode {
		
		@NonNull private Class<?> entity;
		private OrderNode parent;
		private LinkedHashSet<OrderNode> children = new LinkedHashSet<>();
		
		public void addChild(OrderNode chield) {
			chield.parent = this;
			children.add(chield);
		}
		
		public void addChildren(Set<OrderNode> chields) {
			chields.forEach(this::addChild);
		}
		
		public boolean removeChild(OrderNode chield) {
			return children.remove(chield);
		}
		
		private OrderNode root() {
			OrderNode node = this;
			for(; node.getParent() != null; node = node.getParent());
			return node;
		}
		
	}
	
}
