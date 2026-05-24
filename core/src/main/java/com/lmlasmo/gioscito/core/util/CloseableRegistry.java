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
import lombok.ToString;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class CloseableRegistry {

	private boolean closed = false;
	
	private Map<Class<?>, LinkedHashSet<? extends Object>> registries = new HashMap<>();
	private Map<Class<?>, LinkedHashSet<OrderNode>> order = new HashMap<>();
	
	public void close() {
		if(closed) throw new UnsupportedOperationException("This registry already is closed");
		
		this.closed = true;
		
		sort();
	}
	
	@SuppressWarnings("unchecked")
	protected <T> Set<T> get(Class<T> type) {
		if(!registries.containsKey(type)) {
			registries.put(type, new LinkedHashSet<>());
		}
		
		LinkedHashSet<T> source = (LinkedHashSet<T>) registries.get(type);
		
		return Collections.unmodifiableSet(source);
	}
	
	@SuppressWarnings("unchecked")
	protected <T extends U, U> void add(@NonNull T entity, Class<U> type) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		if(!registries.containsKey(type)) {
			registries.put(type, new LinkedHashSet<>());
		}
		
		if(!order.containsKey(type)) {
			order.put(type, new LinkedHashSet<>());
		}
		
		LinkedHashSet<T> source = (LinkedHashSet<T>) registries.get(type);
		LinkedHashSet<OrderNode> nodeSource = order.get(type);
		
		remove((Class<T>) entity.getClass(), type);
		
		source.add(entity);
		
		OrderNode existing = removeExistingOrder(nodeSource, type);
		
		if(existing != null) {
			if(existing.getParent() != null) {
				existing.getParent().addChield(existing);
			}else {
				nodeSource.add(existing);
			}
		}else {
			nodeSource.add(new OrderNode(entity.getClass()));
		}
	}
	
	@SuppressWarnings("unchecked")
	protected <T extends U, U> void addBefore(@NonNull T entity, @NonNull Class<? extends U> target, Class<U> type) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		if(!registries.containsKey(type)) {
			registries.put(type, new LinkedHashSet<>());
		}
		
		LinkedHashSet<T> source = (LinkedHashSet<T>) registries.get(type);
		source.add(entity);
		
		insertBeforeOrAfterType((Class<T>)entity.getClass(), target, type, true);
	}
	
	@SuppressWarnings("unchecked")
	protected <T extends U, U> void addAfter(@NonNull T entity, @NonNull Class<? extends U> target, Class<U> type) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		if(!registries.containsKey(type)) {
			registries.put(type, new LinkedHashSet<>());
		}
		
		LinkedHashSet<T> source = (LinkedHashSet<T>) registries.get(type);
		source.add(entity);
		
		insertBeforeOrAfterType((Class<T>)entity.getClass(), target, type, false);
	}
	
	@SuppressWarnings("unchecked")
	protected <T extends U, U> void remove(@NonNull Class<T> clazz, Class<U> type) {
		if(isClosed()) throw new UnsupportedOperationException("This registry is closed");
		
		LinkedHashSet<T> source = (LinkedHashSet<T>) registries.get(type);
		
		if(source != null) {
			source.removeIf(t -> t.getClass().equals(clazz));
		}
	}
	
	private <T extends U, U> void insertBeforeOrAfterType(@NonNull Class<T> entity, @NonNull Class<? extends U> target, Class<U> type, boolean insertBefore) {
		if(!order.containsKey(type)) {
			order.put(type, new LinkedHashSet<>());
		}
		
		LinkedHashSet<OrderNode> source = (LinkedHashSet<OrderNode>) order.get(type);
		
		boolean inserted = false;
		
		OrderNode existing = removeExistingOrder(source, entity);
		
		for(OrderNode node: source) {
			int originalHashCode = node.hashCode();
			
			insertBeforeOrAfterType(node.getChields(), entity, target, existing, insertBefore);
			
			inserted = (node.hashCode() != originalHashCode);
		}
		
		if(!inserted) {
			OrderNode newOrder = new OrderNode(target);
			
			if(existing != null) {
				if(insertBefore) {
					if(existing.getParent() != null) {
						existing.getParent().addChield(newOrder);
						existing.getParent().removeChield(existing);
					}
					newOrder.addChield(existing);
					source.add(newOrder);
				}else {
					existing.addChield(newOrder);
					source.add(existing);
				}
			}else if(insertBefore) {
				OrderNode newOrderParent = new OrderNode(entity);
				newOrderParent.addChield(newOrder);
				source.add(newOrderParent);
			}else {
				newOrder.addChield(new OrderNode(entity));
				source.add(newOrder);
			}
		}
	}
	
	private <T extends U, U> void insertBeforeOrAfterType(Set<OrderNode> nodes, Class<T> entity, Class<? extends U> target,
			OrderNode existing, boolean isBefore) {
		
		if(nodes == null) return;
		
		for(OrderNode node: nodes) {
			if(node.getEntity().equals(target)) {
				OrderNode newNode = new OrderNode(entity);
				
				OrderNode parent = node.getParent();
				OrderNode highParent = parent;
				
				if(parent != null) {
					for(;highParent.getParent() != null; highParent = highParent.getParent());
				}
				
				if(existing != null) {
					newNode.addChields(existing.getChields());
					existing.getParent().addChield(newNode);
				}
				
				if(isBefore) {
					if(existing.getParent() != null) {
						newNode.getParent().addChield(highParent);
					}else {
						newNode.addChield(node);
						
						if(parent == null) {
							nodes.add(newNode);
						}else {
							parent.addChield(newNode);
						}
						
						if(parent.getChields().contains(node)) {
							parent.removeChield(node);
						}
					}
				}else {
					OrderNode existingHighParent = existing.getParent();
					
					if(existingHighParent.getParent() != null) {
						for(;existingHighParent.getParent() != null; existingHighParent = existingHighParent.getParent());
					}
					
					node.addChield(existingHighParent);
				}
				
				continue;
			}
		}
	}
	
	private <T> OrderNode removeExistingOrder(Set<OrderNode> nodes, Class<T> entity) {
		for(OrderNode node: nodes) {
			if(node.getEntity().equals(entity)) {
				return node;
			}
			
			OrderNode order = removeExistingOrder(node.getChields(), entity);
			
			if(order != null) {
				if(order.getParent() != null) {
					order.getParent().removeChield(order);
				}else {
					nodes.remove(order);
				}
				
				return order;
			}
		}
		
		return null;
	}
	
	private void sort() {
		for(Entry<Class<?>, LinkedHashSet<?>> ey: registries.entrySet()) {
			LinkedHashSet<OrderNode> source = (LinkedHashSet<OrderNode>) order.get(ey.getKey());
			
			sort(ey.getValue(), source);
		}
	}
	
	private <T> void sort(LinkedHashSet<T> registry, LinkedHashSet<OrderNode> nodes) {
		LinkedHashSet<T> sortedRegistry = new LinkedHashSet<>();
		
		Set<OrderNode> visited = new HashSet<>();
		
		for(OrderNode node: nodes) {
			sort(registry, sortedRegistry, node, visited);
		}
		
		registry.clear();
		registry.addAll(sortedRegistry);
	}
	
	private <T> void sort(LinkedHashSet<T> registry, LinkedHashSet<T> sortedRegistry, OrderNode node, Set<OrderNode> visited) {
		sort(registry, sortedRegistry, node);
		
		for(OrderNode inode: node.getChields()) {
			if(visited.contains(inode)) {
				throw new RuntimeException("Cicle: %s -> %s".formatted(node.getEntity(), inode.getEntity()));
			}
			
			sort(registry, sortedRegistry, inode);
			
			visited.add(inode);
			
			sort(registry, sortedRegistry, inode, visited);
		}
	}
	
	private <T> void sort(LinkedHashSet<T> registry, LinkedHashSet<T> sortedRegistry, OrderNode node) {
		for(T v: registry) {
			if(node.getEntity().equals(v.getClass())) {
				sortedRegistry.add(v);
			}
		}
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
	@ToString(exclude = "parent")
	@EqualsAndHashCode(cacheStrategy = CacheStrategy.LAZY)
	@RequiredArgsConstructor
	private class OrderNode {
		
		@NonNull private Class<?> entity;
		private OrderNode parent;
		private LinkedHashSet<OrderNode> chields = new LinkedHashSet<>();
		
		public void addChield(OrderNode chield) {
			chield.parent = this;
			chields.add(chield);
		}
		
		public void addChields(Set<OrderNode> chields) {
			chields.forEach(n -> {
				n.parent = this;
				this.chields.add(n);
			});
		}
		
		public boolean removeChield(OrderNode chield) {
			return chields.remove(chield);
		}
		
	}
	
}
