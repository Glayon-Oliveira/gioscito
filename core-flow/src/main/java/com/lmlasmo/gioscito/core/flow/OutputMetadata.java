package com.lmlasmo.gioscito.core.flow;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OutputMetadata {

	private Map<String, Object> headers = new HashMap<>();
	
	public Map<String, Object> getHeaders() {
		return Collections.unmodifiableMap(headers);
	}
	
	public void addHeader(String key, Object value) {
		if(!headers.containsKey(key)) {
			headers.put(key, value);
		}
	}
	
	public void replaceHeader(String key, Object value) {
		headers.put(key, value);
	}
	
}
