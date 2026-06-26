package com.lmlasmo.gioscito.core.flow.crud.update;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiFunction;

import com.lmlasmo.gioscito.core.content.Content;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class SetterUpdateContent extends UpdateContentMap<SetterElement> {

	private static final long serialVersionUID = 1L;
	
	public SetterUpdateContent(Map<String, ? extends SetterElement> map) {
		super(map);
	}
	
	public void putIf(BiFunction<String, SetterElement, SetterElement> func) {
		Set<String> paths = keySet(true);
		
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
		Set<String> paths = keySet(true);
		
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
	public Set<String> keySet(boolean pathMode) {
		return keySet(pathMode, false, false);
	}
	
	@Override
	public Set<String> keySet(boolean pathMode, boolean useDecorator) {
		return keySet(pathMode, useDecorator, false);
	}
	
	public Set<String> keySet(boolean pathMode, boolean useDecorator, boolean includeInnerArray) {
		if(!pathMode) {
			return keySet();
		}
		
		return extractPaths(this, useDecorator, includeInnerArray);
	}
	
	public Map<String, Object> pathValueMap() {
		return extractPathValue(this);
	}
	
	private Set<String> extractPaths(Map<String, SetterElement> setter, boolean useDecorator, boolean includeInnerArray) {
		Set<String> paths = new LinkedHashSet<>();
		
		for(Entry<String, SetterElement> elementEy: setter.entrySet()) {
			SetterElement element = elementEy.getValue();
			String key = useDecorator ? applyArrayDecorator(elementEy.getKey(), element) : elementEy.getKey();
			
			extractPaths(key, element, useDecorator, includeInnerArray)
			.forEach(paths::add);
		}
		
		return paths;
	}
	
	private Set<String> extractPaths(String key, SetterElement element, boolean useDecorator, boolean includeInnerArray) {
		Set<String> paths = new LinkedHashSet<>();
		
		if(element instanceof ValueSetterElement<?>) {
			paths.add(key);
		}else if(element instanceof MapSetterElement mapSetter && !mapSetter.isEmpty()) {
			extractPaths(mapSetter, useDecorator, includeInnerArray)
			.stream()
			.map(k -> String.join(".", key, k))
			.forEach(paths::add);
		}else if(element instanceof ArraySetterElement arraySetter && !arraySetter.isEmpty() && includeInnerArray) {
			arraySetter.stream()
			.flatMap(v -> extractPaths(key, v, useDecorator, includeInnerArray).stream())
			.forEach(paths::add);
		}else if(element instanceof SuperSetterElement spElement){
			extractPaths(key, spElement.getSubElement(), useDecorator, includeInnerArray)
			.forEach(paths::add);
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
			}else if(element instanceof AppendSetterElement appendSetter) {
				Content content = new UpdateContent(
						new SetterUpdateContent(Map.of(key, appendSetter)))
						.toContent();
				
				List<?> append = (List<?>) content.getValue(key);
				
				map.put(key, append.get(0));
			}else if(element instanceof IndexSetterElement indexSetter) {
				extractPathValue(Map.of(key, indexSetter.getSubElement()))
				.forEach(map::put);
			}
		}
		
		return map;
	}
	
	protected MapUpdateElement<SetterElement> mountInnerElement(String path, SetterElement element) {
		return mountInnerSetterElement(path, element);
	}
	
	public static MapSetterElement mountInnerSetterElement(String path, SetterElement element) {
		String[] parts = path.split("\\.", 2);
		
		MapSetterElement mapSetterElement = new MapSetterElement();
		
		if(parts.length == 1) {
			mapSetterElement.put(path, element);
			return mapSetterElement;
		}
		
		mapSetterElement.put(
				parts[0],
				mountInnerSetterElement(
					parts[1],
					element)
				);
		
		return mapSetterElement;
	}
	
}
