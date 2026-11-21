package com.lmlasmo.gioscito.schema.resource;

import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.data.CRUDOperationType;
import com.lmlasmo.gioscito.core.schema.ResourceProperty;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class CRUDResourceProperty implements ResourceProperty {
	
	private final String name = "CRUD";
	@NonNull private Map<CRUDOperationType, Set<Pair>> pairs;

	@Getter
	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class Pair {
		
		@NonNull private String pipeName;
		@NonNull private String collectionName;
		private boolean usingId = false;
		
	}

}
