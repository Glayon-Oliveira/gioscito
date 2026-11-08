package com.lmlasmo.gioscito.core.flow.content;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiConsumer;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

public class Content implements ContentDefinition, Iterable<Entry<String, Object>> {

	private Map<String, Object> map;
	
	public Content(@NonNull Map<String, Object> map) {
		this.map = Collections.unmodifiableMap(map);
	}
	
	public Object getValue(String key) {
		return map.get(key);
	}	
	
	public Set<String> getKeys() {
		return this.map.keySet();
	}
	
	public Map<String, Object> toMap() {
		return Collections.unmodifiableMap(this.map);
	}
	
	public void forEach(BiConsumer<String, Object> action) {
		map.forEach(action);
	}
	
	public Iterator<Entry<String, Object>> iterator() {
		return map.entrySet().iterator();
	}
	
	public ReBuilder builder() {
		return new ReBuilder(new HashMap<>(map));
	}
	
	@RequiredArgsConstructor
	public class ReBuilder {
		
		@NonNull private Map<String, Object> map;
		
		public ReBuilder add(String key, Object value) {
			if(!map.containsKey(key)) {
				map.put(key, value);
			}
			return this;
		}
		
		public ReBuilder addAll(Map<String, Object> m) {
			m.forEach((k, v) -> {
				if(!map.containsKey(k)) {
					map.put(k, v);
				}
			});
			
			return this;
		}
		
		public ReBuilder remove(String key) {
			map.remove(key);
			return this;
		}
		
		public ReBuilder replace(String key, Object value) {
			if(map.containsKey(key)) {
				map.put(key, value);
			}
			
			return this;
		}
		
		public ReBuilder replaceAll(Map<String, Object> m) {
			m.forEach((k, v) -> {
				if(map.containsKey(k)) {
					map.put(k, v);
				}
			});
			
			return this;
		}
		
		public Content build() {
			return new Content(map);
		}
		
	}
	
}
