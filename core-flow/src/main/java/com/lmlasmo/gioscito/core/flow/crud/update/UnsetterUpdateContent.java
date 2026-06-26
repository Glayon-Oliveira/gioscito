package com.lmlasmo.gioscito.core.flow.crud.update;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

import lombok.NoArgsConstructor;
import lombok.NonNull;

@NoArgsConstructor
public class UnsetterUpdateContent extends UpdateContentMap<UnsetterElement> {

	private static final long serialVersionUID = 1L;
	
	public UnsetterUpdateContent(Map<String, ? extends UnsetterElement> map) {
		super(map);
	}
	
	public void putIf(BiFunction<String, UnsetterElement, UnsetterElement> func) {
		Set<String> paths = keySet(true);
		
		for(String path: paths) {
			String[] parts = path.split("\\.");
			
			Map<String, UnsetterElement> parent = this;
			
			for(int cc = 1; cc <= parts.length; cc++) {
				String partPath = String.join(".", Arrays.copyOfRange(parts, 0, cc));
				
				UnsetterElement element = get(partPath);
				
				UnsetterElement newElement = func.apply(partPath, element);
				
				if(newElement != null) {
					parent.put(parts[cc-1], newElement);
				}else if(element instanceof MapUnsetterElement mapUnsetter) {
					parent = mapUnsetter;
				}
			}
		}
	}
	
	public void removeIf(BiFunction<String, UnsetterElement, Boolean> func) {
		Set<String> paths = keySet(true);
		
		for(String path: paths) {
			String[] parts = path.split("\\.");
			
			Map<String, UnsetterElement> parent = this;
			
			for(int cc = 1; cc <= parts.length; cc++) {
				String partPath = String.join(".", Arrays.copyOfRange(parts, 0, cc));
				
				UnsetterElement element = get(partPath);
				
				boolean remove = false;
				
				if(element instanceof IndexUnsetterElement indexUnsetter) {
					 element = indexUnsetter.getSubElement();
				}
				
				remove = func.apply(partPath, element);
				
				if(remove) {
					parent.remove(parts[cc-1]);
				}else if(element instanceof MapUnsetterElement mapUnsetter) {
					parent = mapUnsetter;
				}
			}
		}
	}

	@Override
	public Set<String> keySet(boolean pathMode) {
		if(!pathMode) {
			return keySet();
		}
		
		return keySet(true, false);
	}
	
	@Override
	public Set<String> keySet(boolean pathMode, boolean useDecorator) {
		if(!pathMode) {
			return keySet();
		}
		
		return extractPaths(this, useDecorator);
	}
	
	public Map<String, Boolean> pathValueMap() {
		return extractPathValue(this);
	}
	
	private Map<String, Boolean> extractPathValue(Map<String, UnsetterElement> setter) {
		Map<String, Boolean> map = new LinkedHashMap<>();
		
		for(Entry<String, UnsetterElement> elementEy: setter.entrySet()) {
			UnsetterElement element = elementEy.getValue();
			String key = applyArrayDecorator(elementEy.getKey(), element);
			
			if(element instanceof ValueUnsetterElement valueUnsetter) {
				map.put(key, valueUnsetter.isUnset());
			}else if(element instanceof MapUnsetterElement mapUnsetter) {
				extractPathValue(mapUnsetter)
				.entrySet()
				.stream()
				.map(ey -> {
					String k = String.join(".", key, ey.getKey());
					return new SimpleEntry<>(k, ey.getValue());
				})
				.forEach(ey -> map.put(ey.getKey(), ey.getValue()));
			}else if(element instanceof IndexUnsetterElement indexUnetter) {
				extractPathValue(Map.of(key, indexUnetter.getSubElement()))
				.forEach(map::put);
			}
		}
		
		return map;
	}
	
	private Set<String> extractPaths(Map<String, UnsetterElement> unsetter, boolean useDecorator) {
		Set<String> paths = new LinkedHashSet<>();
		
		for(Entry<String, UnsetterElement> elementEy: unsetter.entrySet()) {
			UnsetterElement element = elementEy.getValue();
			String key = useDecorator ? applyArrayDecorator(elementEy.getKey(), element) : elementEy.getKey();
			
			extractPaths(key, element, useDecorator)
			.forEach(paths::add);
		}
		
		return paths;
	}
	
	private Set<String> extractPaths(String key, UnsetterElement element, boolean useDecorator) {
		Set<String> paths = new LinkedHashSet<>();
		
		if(element instanceof ValueUnsetterElement) {
			paths.add(key);
		}else if(element instanceof MapUnsetterElement mapUnsetter) {
			extractPaths(mapUnsetter, useDecorator)
			.stream()
			.map(k -> String.join(".", key, k))
			.forEach(paths::add);
		}else if(element instanceof IndexUnsetterElement indexUnsetter) {
			extractPaths(key, indexUnsetter.getSubElement(), useDecorator)
			.forEach(paths::add);
		}else {
			paths.add(key);
		}
		
		return paths;
	}
	
	private String applyArrayDecorator(String key, UnsetterElement element) {
		if(element instanceof IndexUnsetterElement indexSetter) {
			key += "["+indexSetter.getIndex()+"]";
		}
		
		return key;
	}
	
	@Override
	protected MapUpdateElement<UnsetterElement> mountInnerElement(String path, UnsetterElement element) {
		return mountInnerUnsetterElement(path, element);
	}
	
	public static MapUnsetterElement mountInnerUnsetterElement(String path, UnsetterElement element) {
		String[] parts = path.split("\\.", 2);
		
		MapUnsetterElement mapUnsetterElement = new MapUnsetterElement();
		
		if(parts.length == 1) {
			mapUnsetterElement.put(path, element);
			return mapUnsetterElement;
		}
		
		mapUnsetterElement.put(
				parts[0],
				mountInnerUnsetterElement(
					parts[1],
					element)
				);
		
		return mapUnsetterElement;
	}
	

	
	static final class UnmodifiableUnsetterUpdateContent extends UnsetterUpdateContent {

		private static final long serialVersionUID = 1L;
		
		public UnmodifiableUnsetterUpdateContent(Map<String, ? extends UnsetterElement> map) {
			super(map);
		}
		
		@Override
		public UnsetterElement put(String key, UnsetterElement value) {
			throw new UnsupportedOperationException();
		}
		
		@Override
		public void putAll(Map<? extends String, ? extends UnsetterElement> m) {
			throw new UnsupportedOperationException();
		}
		
		@Override
		public UnsetterElement putIfAbsent(String key, UnsetterElement value) {
			throw new UnsupportedOperationException();
		}
		
		@Override
		public UnsetterElement remove(Object key) {
			throw new UnsupportedOperationException();
		}
		
		@Override
		public boolean remove(Object path, @NonNull Object value) {
			throw new UnsupportedOperationException();
		}
		
		@Override
		protected boolean removeEldestEntry(java.util.Map.Entry<String, UnsetterElement> eldest) {
			throw new UnsupportedOperationException();
		}
		
		@Override
		public void replaceAll(BiFunction<? super String, ? super UnsetterElement, ? extends UnsetterElement> function) {
			throw new UnsupportedOperationException();
		}
		
		@Override
		public UnsetterElement compute(String key, BiFunction<? super String, ? super UnsetterElement, ? extends UnsetterElement> remappingFunction) {
			throw new UnsupportedOperationException();
		}
		
		@Override
		public UnsetterElement computeIfAbsent(String key, Function<? super String, ? extends UnsetterElement> mappingFunction) {
			throw new UnsupportedOperationException();
		}
		
		@Override
		public UnsetterElement computeIfPresent(String key, BiFunction<? super String, ? super UnsetterElement, ? extends UnsetterElement> remappingFunction) {
			throw new UnsupportedOperationException();
		}
		
		@Override
		public UnsetterElement merge(String key, UnsetterElement value, BiFunction<? super UnsetterElement, ? super UnsetterElement, ? extends UnsetterElement> remappingFunction) {
			throw new UnsupportedOperationException();
		}
		
		@Override
		public boolean replace(String key, UnsetterElement oldValue, UnsetterElement newValue) {
			throw new UnsupportedOperationException();
		}
		
		@Override
		public UnsetterElement replace(String key, UnsetterElement value) {
			throw new UnsupportedOperationException();
		}
		
		@Override
		public void clear() {
			throw new UnsupportedOperationException();
		}
		
		@Override
		public Set<Entry<String, UnsetterElement>> entrySet() {
			return Collections.unmodifiableSet(super.entrySet());
		}
		
	}
	
}
