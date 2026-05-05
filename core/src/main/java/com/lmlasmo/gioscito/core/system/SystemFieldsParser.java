package com.lmlasmo.gioscito.core.system;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SystemFieldsParser {
	
	@NonNull private Set<SystemField> systemFields;
	
	public Map<String, Object> parse(Map<String, Object> fields) {
		Map<String, Object> map = new HashMap<>(fields);
		
		for(Entry<String, Object> ey: fields.entrySet()) {
			SystemField systemField = systemFields.stream()
					.filter(sf -> sf.getName().equals(ey.getKey()))
					.findFirst()
					.orElse(null);
			
			if(systemField == null) continue;
			
			Object value = systemField.parse(ey.getValue());
			map.put(ey.getKey(), value);
		}
		
		return map;
	}
	
}
