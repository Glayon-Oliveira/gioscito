package com.lmlasmo.gioscito.core.flow;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
public class OutputMetadata {

	@Getter private Integer status;
	
	private Map<String, Object> headers = new HashMap<>();
	
	public void setStatus(int status) {
		if(Integer.toString(status).length() != 3) {
			throw new IllegalArgumentException("The HTTP status must be between 100 and 999.");
		}
		
		this.status = status;
	}
	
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
