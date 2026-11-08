package com.lmlasmo.gioscito.core.flow.content.update;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@NoArgsConstructor
abstract class UpdateContentMap<T extends UpdateElement<?>> extends LinkedHashMap<String, T> {

	private static final long serialVersionUID = 1L;
	
	public UpdateContentMap(Map<String, ? extends T> map) {
		super(map);
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public T get(@NonNull Object path) {
		String[] parts = path.toString().split("\\.");
		UpdateElement<?> current = super.get(parts[0]);
		
		for(int cc = 1; cc < parts.length && current != null; cc++) {
			if(current instanceof SuperUpdateElement<?, ?> spElement) {
				current = spElement.getSubElement();
			}
			
			if(current instanceof MapUpdateElement<?> mapElement) {
				current = mapElement.get(parts[cc]);
			}else {
				current = null;
			}
		}
		
		return (T) current;
	}
	
	@Override
	public T getOrDefault(@NonNull Object path, @NonNull T defaultValue) {
		T found = get(path);
		
		return found != null ? found : defaultValue;
	}

	@SuppressWarnings("unchecked")
	@Override
	public T put(@NonNull String path, @NonNull T value) {
		UpdateElement<?> old = null;
		
		String[] parts = path.split("\\.");
		
		if(parts.length == 1) {
			return super.put(path, value);
		}
		
		MapUpdateElement<UpdateElement<?>> parent = null;
		UpdateElement<?> current = super.get(parts[0]);
		
		for(int cc = 1; cc < parts.length; cc++) {
			if(current instanceof SimpleUpdateElement<?>) {
				if(cc == parts.length-1) {
					old = null;
					break;
				}
				
				current = null;
			}
			
			if(current instanceof SuperUpdateElement<?,?> spElement) {
				current = spElement.getSubElement();
			}
			
			if(current instanceof MapUpdateElement<?> mapElement) {
				parent = (MapUpdateElement<UpdateElement<?>>) mapElement;
				current = mapElement.get(parts[cc]);
			}
			
			if(current != null && cc == parts.length-1) {
				old = current;
				
				if(parent != null) {
					parent.put(parts[cc], value);
				}else {
					this.put(parts[0], value);
				}
				
				break;
			}else if(current == null) {
				MapUpdateElement<?> mapElement = buildMapElement(
						String.join(".", Arrays.copyOfRange(parts, cc, parts.length)),
						value
						);
				
				if(parent != null) {
					String field = parts[cc];
					parent.put(field, mapElement.get(field));
				}else {
					super.put(parts[0], (T) mapElement);
				}
				
				break;
			}
		}
		
		return (T) old;
	}
	
	@Override
	public void putAll(@NonNull Map<? extends String, ? extends T> m) {
		for(Entry<? extends String, ? extends T> ey: m.entrySet()) {
			put(ey.getKey(), ey.getValue());
		}
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public T remove(@NonNull Object path) {
		String[] parts = path.toString().split("\\.");
		
		UpdateElement<?> current = super.get(parts[0]);
		
		for(int cc = 1; cc < parts.length && current != null; cc++) {
			String part = parts[cc];
			
			if(current instanceof SuperUpdateElement<?,?> spElement) {
				current = spElement.getSubElement();
			}
			
			if(current instanceof MapUpdateElement<?> mapElement) {
				current = mapElement.get(part);
			}else {
				current = null;
			}
		}
		
		if(current != null) {
			UpdateElement<?> parent = current.getParent();
			
			if(parent instanceof SuperUpdateElement<?,?>) {
				current = parent;
			}
			
			if(current.getParent() instanceof MapUpdateElement<?> mapElement) {
				mapElement.remove(parts[parts.length-1]);
			}else if(current.getParent() == null) {
				super.remove(parts[0]);
			}
		}
		
		return (T) current;
	}
	
	@Override
	public boolean remove(@NonNull Object path, @NonNull Object value) {
		T found = get(path);
		
		if(value.equals(found)) {
			return remove(path) != null;
		}
		
		return false;
	}
	
	@Override
	public T merge(@NonNull String path, @NonNull T value,
			@NonNull BiFunction<? super T, ? super T, ? extends T> remappingFunction) {
		
		T old = get(path);
		
		if(old == null) {
			put(path, value);
			return value;
		}
		
		T remappedElement = remappingFunction.apply(old, value);
		
		if(remappedElement == null) {
			remove(path);
			return null;
		}
		
		put(path, remappedElement);
		return remappedElement;
	}
	
	@Override
	public T compute(@NonNull String path, @NonNull BiFunction<? super String, ? super T, ? extends T> remappingFunction) {
		T old = get(path);
		T remappedElement = remappingFunction.apply(path, old);
		
		if(remappedElement != null && !remappedElement.equals(old)) {
			put(path, remappedElement);
			return remappedElement;
		}else if(remappedElement == null && old != null) {
			remove(path);
			return null;
		}
		
		return old;
	}
	
	@Override
	public T computeIfAbsent(@NonNull String path, @NonNull Function<? super String, ? extends T> mappingFunction) {
		return compute(path, (p, v) -> {
			if(v == null) {
				return mappingFunction.apply(p);
			}
			
			return v;
		});
	}
	
	@Override
	public T computeIfPresent(@NonNull String path, @NonNull BiFunction<? super String, ? super T, ? extends T> remappingFunction) {
		return compute(path, (p, v) -> {
			if(v != null) {
				return remappingFunction.apply(p, v);
			}
			
			return v;
		});
	}
	
	@Override
	public T putIfAbsent(@NonNull String path, @NonNull T value) {
		T old = get(path);
		
		if(old != null) {
			return old;
		}
		
		put(path, value);
		return value;
	}
	
	@Override
	public boolean replace(@NonNull String path, @NonNull T oldValue, @NonNull T newValue) {
		T old = get(path);
		
		if(!oldValue.equals(old)) {
			return false;
		}
		
		put(path, newValue);
		return true;
	}
	
	@Override
	public T replace(@NonNull String path, @NonNull T value) {
		T old = get(path);
		
		if(old == null) {
			return null;
		}
		
		return put(path, value);
	}
	
	@Override
	public void replaceAll(@NonNull BiFunction<? super String, ? super T, ? extends T> function) {
		Set<String> paths = keySet(KeyOptions.options().usePathMode());
		
		for(String path: paths) {
			T old = get(path);
			
			T newElement = function.apply(path, old);
			
			if(newElement == null && old != null) {
				remove(path);
			}else if((old != null && !old.equals(newElement)) || old == null) {
				put(path, newElement);
			}
		}
	}
	
	@Override
	public boolean containsKey(@NonNull Object path) {
		return get(path) != null;
	}
	
	@Override
	public Set<String> keySet() {
		return super.keySet();
	}
	
	public abstract Set<String> keySet(KeyOptions pathMode);
	
	protected abstract MapUpdateElement<?> buildMapElement(String path, T element);
	
	@Getter
	@NoArgsConstructor(access = AccessLevel.PACKAGE)
	static class KeyOptions {
		
		private boolean pathMode = false;
		private boolean allowedArrayDecorator = false;
		
		public static KeyOptions options() {
			return new KeyOptions();
		}
		
		public KeyOptions usePathMode() {
			this.pathMode = true;
			return this;
		}
		
		public KeyOptions allowArrayDecorator() {
			this.allowedArrayDecorator = true;
			return this;
		}
		
	}
	
}
