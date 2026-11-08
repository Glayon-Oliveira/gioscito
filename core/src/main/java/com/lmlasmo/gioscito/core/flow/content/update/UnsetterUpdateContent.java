package com.lmlasmo.gioscito.core.flow.content.update;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiFunction;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class UnsetterUpdateContent extends UpdateContentMap<UnsetterElement> {

	private static final long serialVersionUID = 1L;
	
	public UnsetterUpdateContent(Map<String, ? extends UnsetterElement> map) {
		super(map);
	}
	
	public void putIf(BiFunction<String, UnsetterElement, UnsetterElement> func) {
		Set<String> paths = keySet(KeyOptions.options().usePathMode());
		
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
		Set<String> paths = keySet(KeyOptions.options().usePathMode());
		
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
	public Set<String> keySet(UpdateContentMap.KeyOptions options) {
		if(!options.isPathMode()) {
			return keySet();
		}
		
		return extractPaths(this, options);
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
	
	private Set<String> extractPaths(Map<String, UnsetterElement> unsetter, UpdateContentMap.KeyOptions options) {
		Set<String> paths = new LinkedHashSet<>();
		
		for(Entry<String, UnsetterElement> elementEy: unsetter.entrySet()) {
			UnsetterElement element = elementEy.getValue();
			String key = options.isAllowedArrayDecorator() ? applyArrayDecorator(elementEy.getKey(), element) : elementEy.getKey();
			
			extractPaths(key, element, options)
			.forEach(paths::add);
		}
		
		return paths;
	}
	
	private Set<String> extractPaths(String key, UnsetterElement element, UpdateContentMap.KeyOptions options) {
		Set<String> paths = new LinkedHashSet<>();
		
		if(element instanceof MapUnsetterElement mapUnsetter) {
			extractPaths(mapUnsetter, options.usePathMode())
			.stream()
			.map(k -> String.join(".", key, k))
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
	protected MapUpdateElement<UnsetterElement> buildMapElement(String path, UnsetterElement element) {
		return buildMapUnsetterElement(path, element);
	}
	
	public static MapUnsetterElement buildMapUnsetterElement(String path, UnsetterElement element) {
		String[] parts = path.split("\\.", 2);
		
		MapUnsetterElement mapUnsetterElement = new MapUnsetterElement();
		
		if(parts.length == 1) {
			mapUnsetterElement.put(path, element);
			return mapUnsetterElement;
		}
		
		mapUnsetterElement.put(
				parts[0],
				buildMapUnsetterElement(
					parts[1],
					element)
				);
		
		return mapUnsetterElement;
	}
	
	@Getter
	public static final class KeyOptions extends UpdateContentMap.KeyOptions {
		
		public static KeyOptions options() {
			return new KeyOptions();
		}
		
		public KeyOptions usePathMode() {
			return (KeyOptions) super.usePathMode();
		}
		
		public KeyOptions allowArrayDecorator() {
			return (KeyOptions) super.allowArrayDecorator();
		}
		
	}
	
}
