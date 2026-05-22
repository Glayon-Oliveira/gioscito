package com.lmlasmo.gioscito.core.flow;

import java.util.Collections;
import java.util.Map;

import lombok.Getter;

@Getter
public class InputMetadata {

	private Map<String, String> params;
	private Map<String, String> headers;
	
	public InputMetadata(Map<String, String> params, Map<String, String> headers) {
		this.params = Collections.unmodifiableMap(params);
		this.headers = Collections.unmodifiableMap(headers); 
	}
	
}
