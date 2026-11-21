package com.lmlasmo.gioscito.core.flow;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.Getter;

@Getter
public class InputMetadata {

	private List<String> command;
	private String method;
	private Map<String, String> params;
	private Map<String, String> headers;
	
	public InputMetadata(List<String> command, String method, Map<String, String> params, Map<String, String> headers) {
		this.command = command;
		this.method = method;
		this.params = Collections.unmodifiableMap(params);
		this.headers = Collections.unmodifiableMap(headers); 
	}
	
	public Map<String, Object> getPathVariables(List<String> command) {
		Map<String, Object> map = new HashMap<>();
		
		for(int cc = 0; cc < command.size(); cc++) {
			String segmentCommand = command.get(cc);
			
			if(segmentCommand.startsWith("{") && segmentCommand.endsWith("}")) {
				String variableKey = segmentCommand.substring(1, segmentCommand.length()-1);
				
				map.put(variableKey, this.command.get(cc));
			}
		}
		
		return map;
	}
	
}
