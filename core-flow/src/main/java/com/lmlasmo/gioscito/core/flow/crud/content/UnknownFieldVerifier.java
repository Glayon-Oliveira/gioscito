package com.lmlasmo.gioscito.core.flow.crud.content;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.system.SystemField;

import lombok.Getter;
import lombok.NonNull;

public class UnknownFieldVerifier {
	
	private Map<String, FieldScheme> fieldMap;
	
	@Getter private Set<String> systemFieldKeys;
	
	public UnknownFieldVerifier(@NonNull CollectionScheme collection, @NonNull Set<SystemField> systemFields) {
		this.fieldMap = collection.getFields().stream()
				.collect(Collectors.toMap(FieldScheme::getName, f -> f));
		
		this.systemFieldKeys = systemFields.stream()
				.map(SystemField::getName)
				.collect(Collectors.toSet());
	}
	
	public void verify(Set<String> keys) {
		verify(keys, false);
	}
	
	public void verify(Set<String> keys, boolean allowSystemKeys) {
		Set<String> rejectKeys = new HashSet<>();
		
		for(String key: keys) {
			if(!(fieldMap.containsKey(key) || (allowSystemKeys && systemFieldKeys.contains(key)))) {
				rejectKeys.add(key);
			}
		}
		
		if(!rejectKeys.isEmpty()) {
			throw new UnknownFieldsException(rejectKeys);
		}
	}
	
}
