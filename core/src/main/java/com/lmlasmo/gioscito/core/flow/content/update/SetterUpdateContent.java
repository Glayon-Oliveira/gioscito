package com.lmlasmo.gioscito.core.flow.content.update;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiFunction;

import com.lmlasmo.gioscito.core.flow.content.Content;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class SetterUpdateContent extends UpdateContentMap<SetterElement> {

	private static final long serialVersionUID = 1L;
	
	public SetterUpdateContent(Map<String, ? extends SetterElement> map) {
		super(map);
	}
	
	public void putIf(BiFunction<String, SetterElement, SetterElement> func) {
		Set<String> paths = keySet(KeyOptions.options().usePathMode());
		
		for(String path: paths) {
			String[] parts = path.split("\\.");
			
			Map<String, SetterElement> parent = this;
			
			for(int cc = 1; cc <= parts.length; cc++) {
				String partPath = String.join(".", Arrays.copyOfRange(parts, 0, cc));
				
				SetterElement element = get(partPath);
				
				if(element == null) {
					break;
				}

				SetterElement next = element;
				SetterElement newElement = null;
				
				if(element instanceof SuperSetterElement spSetter) {
					next = spSetter.getSubElement();
					SetterElement newSubElement = func.apply(partPath, spSetter.getSubElement());
					
					if(newSubElement instanceof PrimarySetterElement primarySetter) {
						if(spSetter instanceof IndexSetterElement indexSetter) {
							newElement = new IndexSetterElement(indexSetter.getIndex(), primarySetter);
						}else if(spSetter instanceof AppendSetterElement) {
							newElement = new AppendSetterElement(primarySetter);
						}
					}
				}else {
					newElement = func.apply(partPath, element);
				}
				
				if(newElement != null && !newElement.equals(element)) {
					parent.put(parts[cc-1], newElement);
				}else if(next instanceof MapSetterElement mapSetter) {
					parent = mapSetter;
				}
			}
		}
	}
	
	public void removeIf(BiFunction<String, SetterElement, Boolean> func) {
		Set<String> paths = keySet(KeyOptions.options().usePathMode());
		
		for(String path: paths) {
			String[] parts = path.split("\\.");
			
			Map<String, SetterElement> parent = this;
			
			for(int cc = 1; cc <= parts.length; cc++) {
				String partPath = String.join(".", Arrays.copyOfRange(parts, 0, cc));
				
				SetterElement element = get(partPath);
				
				if(element == null) {
					break;
				}
				
				if(element instanceof SuperSetterElement spSetter) {
					element = spSetter.getSubElement();
				}
				
				boolean remove = func.apply(partPath, element);
				
				if(remove) {
					parent.remove(parts[cc-1]);
				}else if(element instanceof MapSetterElement mapSetter) {
					parent = mapSetter;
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
	
	public Map<String, Object> pathValueMap() {
		return extractPathValue(this);
	}
	
	private Set<String> extractPaths(Map<String, SetterElement> setter, UpdateContentMap.KeyOptions options) {
		Set<String> paths = new LinkedHashSet<>();
		
		for(Entry<String, SetterElement> elementEy: setter.entrySet()) {
			SetterElement element = elementEy.getValue();
			String key = options.isAllowedArrayDecorator() ? applyArrayDecorator(elementEy.getKey(), element) : elementEy.getKey();
			
			extractPaths(key, element, options)
			.forEach(paths::add);
		}
		
		return paths;
	}
	
	private Set<String> extractPaths(String key, SetterElement element, UpdateContentMap.KeyOptions options) {
		Set<String> paths = new LinkedHashSet<>();
		
		if(element instanceof ValueSetterElement<?>) {
			paths.add(key);
		}else if(element instanceof MapSetterElement mapSetter && !mapSetter.isEmpty()) {
			extractPaths(mapSetter, options)
			.stream()
			.map(k -> String.join(".", key, k))
			.forEach(paths::add);
		}else if(options instanceof KeyOptions kOp && (kOp.isAllowedNestedSuperFields() || kOp.isAllowedNestedArrayFields())) {
			if(element instanceof ArraySetterElement arraySetter && kOp.isAllowedNestedArrayFields()) {
				arraySetter.stream()
				.flatMap(v -> extractPaths(key, v, kOp).stream())
				.forEach(paths::add);
			}else if(element instanceof SuperSetterElement spElement && kOp.isAllowedNestedSuperFields()){
				extractPaths(key, spElement.getSubElement(), kOp)
				.forEach(paths::add);
			}
		}else {
			paths.add(key);
		}
		
		return paths;
	}
	
	private String applyArrayDecorator(String key, SetterElement element) {
		if(element instanceof ArraySetterElement) {
			key += "[]";
		}else if(element instanceof AppendSetterElement) {
			key += "[+]";
		}else if(element instanceof IndexSetterElement indexSetter) {
			key += "["+indexSetter.getIndex()+"]";
		}
		
		return key;
	}
	
	private Map<String, Object> extractPathValue(Map<String, SetterElement> setter) {
		Map<String, Object> map = new LinkedHashMap<>();
		
		for(Entry<String, SetterElement> elementEy: setter.entrySet()) {
			SetterElement element = elementEy.getValue();
			String key = applyArrayDecorator(elementEy.getKey(), element);
			
			if(element instanceof ValueSetterElement<?> valueSetter) {
				map.put(key, valueSetter.getValue());
			}else if(element instanceof MapSetterElement mapSetter) {
				extractPathValue(mapSetter)
				.entrySet()
				.stream()
				.map(ey -> {
					String k = String.join(".", key, ey.getKey());
					return new SimpleEntry<>(k, ey.getValue());
				})
				.forEach(ey -> map.put(ey.getKey(), ey.getValue()));
			}else if(element instanceof ArraySetterElement arraySetter) {
				Content content = new UpdateContent(
						new SetterUpdateContent(Map.of(key, arraySetter)))
						.toContent();
				
				map.put(key, content.getValue(key));
			}else if(element instanceof SuperSetterElement spSetter) {
				Content content = new UpdateContent(
						new SetterUpdateContent(Map.of(key, spSetter))
						)
						.toContent();
				
				List<?> list = (List<?>) content.getValue(key);
				
				map.put(key, list.get(0));
			}
		}
		
		return map;
	}
	
	protected MapUpdateElement<SetterElement> buildMapElement(String path, SetterElement element) {
		return buildMapSetterElement(path, element);
	}
	
	public static MapSetterElement buildMapSetterElement(String path, SetterElement element) {
		String[] parts = path.split("\\.", 2);
		
		MapSetterElement mapSetterElement = new MapSetterElement();
		
		if(parts.length == 1) {
			mapSetterElement.put(path, element);
			return mapSetterElement;
		}
		
		mapSetterElement.put(
				parts[0],
				buildMapSetterElement(
					parts[1],
					element)
				);
		
		return mapSetterElement;
	}

	@Getter
	public static final class KeyOptions extends UpdateContentMap.KeyOptions {
		
		private boolean allowedNestedArrayFields = false;
		private boolean allowedNestedSuperFields = false;
		
		public static KeyOptions options() {
			return new KeyOptions();
		}
		
		public KeyOptions usePathMode() {
			return (KeyOptions) super.usePathMode();
		}
		
		public KeyOptions allowArrayDecorator() {
			return (KeyOptions) super.allowArrayDecorator();
		}
		
		public KeyOptions allowNestedArrayFields() {
			this.allowedNestedArrayFields = true;
			return this;
		}
		
		public KeyOptions allowNestedSuperFields() {
			this.allowedNestedSuperFields = true;
			return this;
		}
		
	}
	
}
