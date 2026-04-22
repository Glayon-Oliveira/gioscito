package com.lmlasmo.gioscito.core.flow.data;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class PsUpdate {

	private Map<String, Object> updateSet = new HashMap<>();
	
	public PsUpdate set(String key, Object value) {
		updateSet.put(key, value);
		return this;
	}
	
	public PsUpdate setAll(Map<String, Object> values) {
	    updateSet.putAll(values);
	    return this;
	}
	
	public Map<String, Object> getUpdateSet() {
		return Collections.unmodifiableMap(updateSet);
	}
	
}
