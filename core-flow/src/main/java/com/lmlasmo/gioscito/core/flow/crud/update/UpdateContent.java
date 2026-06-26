package com.lmlasmo.gioscito.core.flow.crud.update;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.content.Content;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@NoArgsConstructor
public class UpdateContent {

	private SetterUpdateContent setter = new SetterUpdateContent();
	private UnsetterUpdateContent unsetter = new UnsetterUpdateContent();
	
	public UpdateContent(@NonNull SetterUpdateContent setter) {
		this.setter = setter;
	}
	
	public UpdateContent(@NonNull UnsetterUpdateContent unsetter) {
		this.unsetter = unsetter;
	}
	
	public UpdateContent(@NonNull SetterUpdateContent setter, @NonNull UnsetterUpdateContent unsetter) {
		this.setter = setter;
		this.unsetter = unsetter;
		
		fixUnsetterConflits();
	}
	
	public SetterUpdateContent getSetter() {
		return new SafeSetterUpdateContent(setter) {
			private static final long serialVersionUID = 1L;

			@Override
			protected void fix() {
				fixUnsetterConflits();
			}
		};
	}
	
	public UnsetterUpdateContent getUnsetter() {
		return new SafeUnsetterUpdateContent(unsetter) {
			private static final long serialVersionUID = 1L;
			
			@Override
			protected void fix() {
				fixUnsetterConflits();
			}
		};
	}
	
	public UpdateElement<?> get(String path) {
		UpdateElement<?> target = setter.get(path);
		
		if(target == null) {
			target = unsetter.get(path);
		}
		
		return target;
	}
	
	public Set<String> pathSet() {
		return Stream.concat(
				setter.keySet(true).stream(),
				unsetter.keySet(true).stream()
				)
				.collect(Collectors.toCollection(LinkedHashSet::new));
	}
	
	public Set<String> extractPaths(boolean useDecorator) {
		return Stream.concat(
				setter.keySet(true, useDecorator).stream(),
				unsetter.keySet(true, useDecorator).stream()
				)
				.collect(Collectors.toSet());
	}
	
	public Set<String> extractPaths(boolean useDecorator, boolean includeInnerArray) {
		return Stream.concat(
				setter.keySet(true, useDecorator, includeInnerArray).stream(),
				unsetter.keySet(true, useDecorator).stream()
				)
				.collect(Collectors.toSet());
	}
	
	public Content toContent() {
		return toContent(setter);
	}
	
	public UpdateContent rebuild(Content content) {
		SetterUpdateContent setter = getSetter();
		
		for(Entry<String, Object> ey: content) {
			if(!setter.keySet().contains(ey.getKey())) {
				setter.put(ey.getKey(), buildSetterElement(ey.getValue()));
			}
			
			for(Entry<String, SetterElement> entrySetter: setter.entrySet()) {
				if(!ey.getKey().equals(entrySetter.getKey())) {
					continue;
				}
				
				SetterElement newElement = rebuild(ey.getKey(), ey.getValue(), entrySetter.getValue());
				
				setter.put(ey.getKey(), newElement);
			}
			
		}
		
		return this;
	}
	
	private void fixUnsetterConflits() {
		List<String> list = extractUnsetterConflitedPaths(setter, unsetter);
		
		removeUnsetterConflitedPaths(list, unsetter);
	}
	
	@SuppressWarnings("unchecked")
	private SetterElement rebuild(String key, Object value, SetterElement element) {
		if(value instanceof Map<?, ?> map) {
			if(element instanceof MapSetterElement mapSetter) {
				Map<String, SetterElement> mapElements = new HashMap<>();
				
				for(Entry<String, Object> ey: ((Map<String, Object>) map).entrySet()) {
					String k = ey.getKey();
					
					SetterElement newSetter = rebuild(k, ey.getValue(), mapSetter.get(k));
					
					mapElements.put(k, newSetter);
				}
				
				return new MapSetterElement(mapElements);
			}else if(element instanceof ValueSetterElement<?>) {
				return buildSetterElement(map);
			}
		}else if(value instanceof Collection<?> values) {
			if(element instanceof AppendSetterElement appendSetter) {
				Object next = values.iterator().next();
				
				SetterElement subElement = rebuild(key, next, appendSetter.getSubElement());
				
				if(subElement instanceof PrimarySetterElement) {
					return new AppendSetterElement((PrimarySetterElement) subElement);
				}
				
				return subElement;
			}else if(element instanceof IndexSetterElement indexSetter) {
				Object next = values.iterator().next();
				
				SetterElement subElement = rebuild(key, next, indexSetter.getSubElement());
				
				if(subElement instanceof PrimarySetterElement) {
					return new IndexSetterElement(indexSetter.getIndex(), (PrimarySetterElement) subElement);
				}
				
				return subElement;
			}else if(element instanceof ArraySetterElement arraySetter) {
				Object[] items = values.toArray();
				
				for(int cc = 0; cc<items.length; cc++) {
					if(cc < arraySetter.size()) {
						SetterElement newSetter = rebuild(key, items[cc], arraySetter.get(cc));
						
						if(newSetter instanceof PrimarySetterElement primarySetter) {
							arraySetter.set(cc, primarySetter);
						}
					}else {
						SetterElement newSetter = buildSetterElement(items[cc]);
						
						if(newSetter instanceof PrimarySetterElement primarySetter) {
							arraySetter.add(primarySetter);
						}
					}
				}
				
				return arraySetter;
			}
		}
		
		return new ValueSetterElement<>(value);
	}
	
	private Content toContent(Map<String, SetterElement> setter) {
		Map<String, Object> map = new LinkedHashMap<>();
		
		for(Entry<String, SetterElement> elementEy: setter.entrySet()) {
			String key = elementEy.getKey();
			SetterElement element = elementEy.getValue();
			
			if(element instanceof ValueSetterElement<?> valueSetter) {
				map.put(key, valueSetter.getValue());
			}else if(element instanceof MapSetterElement mapSetter) {
				Content innerContent = toContent(mapSetter);
				
				map.put(key, innerContent.toMap());
			}else if(element instanceof ArraySetterElement arraySetter) {
				List<Object> valueList = new ArrayList<>();
				
				for(SetterElement value: arraySetter) {
					addValues(value, valueList);
				}
				
				map.put(key, valueList);
			}else if(element instanceof AppendSetterElement appendSetter) {
				List<Object> monoList = new ArrayList<>();
				
				addValues(appendSetter.getSubElement(), monoList);
				
				map.put(key, monoList);
			}else if(element instanceof IndexSetterElement indexSetter) {
				List<Object> monoList = new ArrayList<>();
				
				addValues(indexSetter.getSubElement(), monoList);
				
				map.put(key, monoList);
			}
		}
		
		return new Content(map);
	}
	
	private void addValues(SetterElement from, List<Object> to) {
		if(from instanceof ValueSetterElement<?> valueSetter) {
			to.add(valueSetter.getValue());
		}else if(from instanceof MapSetterElement mapSetter) {
			to.add(toContent(mapSetter).toMap());
		}
	}
	
	private void removeUnsetterConflitedPaths(List<String> list, Map<String, UnsetterElement> unsetter) {
		for(String key: list) {
			String[] parts = key.split("\\.");
			
			if(parts.length == 1) {
				unsetter.remove(parts[0]);
			}else {
				String firstPart = parts[0];
				
				if(unsetter.get(firstPart) instanceof MapUnsetterElement map) {
					removeUnsetterConflitedPaths(
							List.of(
								Arrays.copyOfRange(parts, 1, parts.length)
								),
							map);
				}
			}
		}
	}
	
	private List<String> extractUnsetterConflitedPaths(Map<String, SetterElement> setter, Map<String, UnsetterElement> unsetter) {
		List<String> list = new ArrayList<>();
		
		for(Entry<String, SetterElement> setterEy: setter.entrySet()) {
			String setterKey = setterEy.getKey();
			SetterElement setterElement = setterEy.getValue();
			
			for(Entry<String, UnsetterElement> unsetterEy: unsetter.entrySet()) {
				String unsetterKey = unsetterEy.getKey();
				UnsetterElement unseterElement = unsetterEy.getValue();
				
				if(setterKey.equals(unsetterKey)) {
					if(setterElement instanceof MapSetterElement setterMap) {
						if(unseterElement instanceof MapUnsetterElement unsetterMap) {
							extractUnsetterConflitedPaths(setterMap, unsetterMap)
							.stream()
							.map(k -> String.join(".", unsetterKey, k))
							.forEach(list::add);
							
							continue;
						}
					}
					
					list.add(unsetterKey);
					break;
				}
			}
		}
		
		return list;
	}

	@SuppressWarnings("unchecked")
	public static SetterElement buildSetterElement(Object value) {
		if(value instanceof Map<?,?> map) {
			Map<String, SetterElement> mapElements = new HashMap<>();
			
			for(Entry<String, Object> ey: ((Map<String, Object>) map).entrySet()) {
				SetterElement element = buildSetterElement(ey.getValue());
				
				if(element != null) {
					mapElements.put(ey.getKey(), element);
				}
			}
			
			return new MapSetterElement(mapElements);
		}else if(value instanceof Collection<?> values) {
			List<PrimarySetterElement> list = new ArrayList<>();
			
			for(Object item: values) {
				if(item instanceof Collection<?>) {
					continue;
				}
				
				SetterElement element = buildSetterElement(item);
				
				if(element instanceof PrimarySetterElement primarySetter) {
					list.add(primarySetter);
				}
			}
			
			return new ArraySetterElement(list);
		}
		
		return new ValueSetterElement<>(value);
	}
	
	@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
	private static abstract class SafeSetterUpdateContent extends SetterUpdateContent {

		private static final long serialVersionUID = 1L;
		
		@NonNull private SetterUpdateContent setter;
		
		@Override
		public SetterElement put(String path, SetterElement value) {
			SetterElement old = setter.put(path, value);
			fix();
			return old;
		}
		
		@Override
		public void putAll(Map<? extends String, ? extends SetterElement> m) {
			setter.putAll(m);
			fix();
		}
		
		@Override
		public void putIf(BiFunction<String, SetterElement, SetterElement> func) {
			setter.putIf(func);
			fix();
		}
		
		@Override
		public SetterElement remove(Object path) {
			SetterElement removed = setter.remove(path);
			
			if(removed != null) {
				fix();
			}
			
			return removed;
		}
		
		@Override
		public boolean remove(Object path, Object value) {
			boolean removed = setter.remove(path, value);
			
			if(removed) {
				fix();
			}
			
			return removed;
		}
		

		@Override
		public void removeIf(BiFunction<String, SetterElement, Boolean> func) {
			setter.removeIf(func);
			fix();
		}
		
		@Override
		public SetterElement merge(String path, SetterElement value,
				BiFunction<? super SetterElement, ? super SetterElement, ? extends SetterElement> remappingFunction) {
			
			SetterElement current = setter.merge(path, value, remappingFunction);
			fix();
			return current;
		}
		
		@Override
		public SetterElement compute(String path, BiFunction<? super String, ? super SetterElement, ? extends SetterElement> remappingFunction) {
			SetterElement current = setter.compute(path, remappingFunction);
			fix();
			return current;
		}
		
		@Override
		public SetterElement computeIfAbsent(String path, Function<? super String, ? extends SetterElement> mappingFunction) {
			SetterElement current = setter.computeIfAbsent(path, mappingFunction);
			fix();
			return current;
		}
		
		@Override
		public SetterElement computeIfPresent(String path, BiFunction<? super String, ? super SetterElement, ? extends SetterElement> remappingFunction) {
			SetterElement current = setter.computeIfPresent(path, remappingFunction);
			fix();
			return current;
		}
		
		@Override
		public SetterElement putIfAbsent(String path, SetterElement value) {
			SetterElement newElement = setter.putIfAbsent(path, value);
			
			if(newElement != null) {
				fix();
			}
			
			return newElement;
		}
		
		@Override
		public boolean replace(String path, SetterElement oldValue, SetterElement newValue) {
			boolean replaced = setter.replace(path, oldValue, newValue);
			
			if(replaced) {
				fix();
			}
			
			return replaced;
		}
		
		@Override
		public SetterElement replace(String path, SetterElement value) {
			SetterElement current = setter.replace(path, value);
			fix();
			return current;
		}
		
		@Override
		public void replaceAll(BiFunction<? super String, ? super SetterElement, ? extends SetterElement> function) {
			setter.replaceAll(function);
			fix();
		}
		
		@Override
		public boolean isEmpty() {
			return setter.isEmpty();
		}
		
		@Override
		public void clear() {
			setter.clear();
		}
		
		@Override
		public Set<String> keySet() {
			return setter.keySet();
		}
		
		@Override
		public Set<String> keySet(boolean pathMode) {
			return setter.keySet(pathMode);
		}
		
		@Override
		public boolean containsKey(Object path) {
			return setter.containsKey(path);
		}
		
		@Override
		public int size() {
		    return setter.size();
		}

		@Override
		public SetterElement get(Object key) {
		    return setter.get(key);
		}

		@Override
		public SetterElement getOrDefault(Object key, SetterElement defaultValue) {
		    return setter.getOrDefault(key, defaultValue);
		}

		@Override
		public boolean containsValue(Object value) {
		    return setter.containsValue(value);
		}

		@Override
		public Collection<SetterElement> values() {
		    return setter.values();
		}

		@Override
		public Set<Entry<String, SetterElement>> entrySet() {
		    return setter.entrySet();
		}

		@Override
		public boolean equals(Object obj) {
		    return setter.equals(obj);
		}

		@Override
		public int hashCode() {
		    return setter.hashCode();
		}

		@Override
		public String toString() {
		    return setter.toString();
		}

		@Override
		public Object clone() {
		    return setter.clone();
		}

		@Override
		public void forEach(BiConsumer<? super String, ? super SetterElement> action) {
		    setter.forEach(action);
		}
		
		protected abstract void fix();
		
	}
	
	@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
	private static abstract class SafeUnsetterUpdateContent extends UnsetterUpdateContent {

		private static final long serialVersionUID = 1L;
		
		@NonNull private UnsetterUpdateContent unsetter;
		
		@Override
		public UnsetterElement put(String path, UnsetterElement value) {
			UnsetterElement old = unsetter.put(path, value);
			fix();
			return old;
		}
		
		@Override
		public void putAll(Map<? extends String, ? extends UnsetterElement> m) {
			unsetter.putAll(m);
			fix();
		}
		
		@Override
		public void putIf(BiFunction<String, UnsetterElement, UnsetterElement> func) {
			unsetter.putIf(func);
			fix();
		}
		
		@Override
		public UnsetterElement remove(Object path) {
			UnsetterElement removed = unsetter.remove(path);
			
			if(removed != null) {
				fix();
			}
			
			return removed;
		}
		
		@Override
		public boolean remove(Object path, Object value) {
			boolean removed = unsetter.remove(path, value);
			
			if(removed) {
				fix();
			}
			
			return removed;
		}
		
		@Override
		public void removeIf(BiFunction<String, UnsetterElement, Boolean> func) {
			unsetter.removeIf(func);
			fix();
		}
		
		@Override
		public UnsetterElement merge(String path, UnsetterElement value,
				BiFunction<? super UnsetterElement, ? super UnsetterElement, ? extends UnsetterElement> remappingFunction) {
			
			UnsetterElement current = unsetter.merge(path, value, remappingFunction);
			fix();
			return current;
		}
		
		@Override
		public UnsetterElement compute(String path, BiFunction<? super String, ? super UnsetterElement, ? extends UnsetterElement> remappingFunction) {
			UnsetterElement current = unsetter.compute(path, remappingFunction);
			fix();
			return current;
		}
		
		@Override
		public UnsetterElement computeIfAbsent(String path, Function<? super String, ? extends UnsetterElement> mappingFunction) {
			UnsetterElement current = unsetter.computeIfAbsent(path, mappingFunction);
			fix();
			return current;
		}
		
		@Override
		public UnsetterElement computeIfPresent(String path, BiFunction<? super String, ? super UnsetterElement, ? extends UnsetterElement> remappingFunction) {
			UnsetterElement current = unsetter.computeIfPresent(path, remappingFunction);
			fix();
			return current;
		}
		
		@Override
		public UnsetterElement putIfAbsent(String path, UnsetterElement value) {
			UnsetterElement current = unsetter.putIfAbsent(path, value);
			fix();
			return current;
		}
		
		@Override
		public boolean replace(String path, UnsetterElement oldValue, UnsetterElement newValue) {
			boolean replaced = unsetter.replace(path, oldValue, newValue);
			
			if(replaced) {
				fix();
			}
			
			return replaced;
		}
		
		@Override
		public UnsetterElement replace(String path, UnsetterElement value) {
			UnsetterElement current = unsetter.replace(path, value);
			fix();
			return current;
		}
		
		@Override
		public void replaceAll(BiFunction<? super String, ? super UnsetterElement, ? extends UnsetterElement> function) {
			unsetter.replaceAll(function);
			fix();
		}
		
		@Override
		public boolean isEmpty() {
			return unsetter.isEmpty();
		}
		
		@Override
		public void clear() {
			unsetter.clear();
		}
		
		@Override
		public Set<String> keySet() {
			return unsetter.keySet();
		}
		
		@Override
		public Set<String> keySet(boolean pathMode) {
			return unsetter.keySet(pathMode);
		}
		
		@Override
		public boolean containsKey(Object path) {
			return unsetter.containsKey(path);
		}
		
		@Override
		public int size() {
		    return unsetter.size();
		}

		@Override
		public UnsetterElement get(Object key) {
		    return unsetter.get(key);
		}

		@Override
		public UnsetterElement getOrDefault(Object key, UnsetterElement defaultValue) {
		    return unsetter.getOrDefault(key, defaultValue);
		}

		@Override
		public boolean containsValue(Object value) {
		    return unsetter.containsValue(value);
		}

		@Override
		public Collection<UnsetterElement> values() {
		    return unsetter.values();
		}

		@Override
		public Set<Entry<String, UnsetterElement>> entrySet() {
		    return unsetter.entrySet();
		}

		@Override
		public boolean equals(Object obj) {
		    return unsetter.equals(obj);
		}

		@Override
		public int hashCode() {
		    return unsetter.hashCode();
		}

		@Override
		public String toString() {
		    return unsetter.toString();
		}

		@Override
		public Object clone() {
		    return unsetter.clone();
		}

		@Override
		public void forEach(BiConsumer<? super String, ? super UnsetterElement> action) {
		    unsetter.forEach(action);
		}

		protected abstract void fix();
		
	}
	
}
