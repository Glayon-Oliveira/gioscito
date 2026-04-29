package com.lmlasmo.gioscito.core.flow.crud.content;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

import lombok.NonNull;

public class UnknownFieldVerifier {
	
	private Map<String, FieldScheme> fieldMap;
	
	public UnknownFieldVerifier(@NonNull CollectionScheme collection) {
		this.fieldMap = collection.getFields().stream()
				.collect(Collectors.toMap(FieldScheme::getName, f -> f));
	}
	
	public void verify(Set<String> keys) {
		verify(keys, false);
	}
	
	public void verify(Set<String> keys, boolean allowDocumentKeys) {
		Set<String> rejectKeys = new HashSet<>();
		
		for(String key: keys) {
			if(fieldMap.containsKey(key) || (allowDocumentKeys && !documentKeys().contains(key))) {
				rejectKeys.add(key);
			}
		}
		
		if(!rejectKeys.isEmpty()) {
			throw new RuntimeException();
		}
	}
	
	public Set<String> documentKeys() {
		return Set.of("__id", "created_at", "updated_at");
	}
	
}
