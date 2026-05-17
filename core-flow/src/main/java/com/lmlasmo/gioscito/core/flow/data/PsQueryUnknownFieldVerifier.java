package com.lmlasmo.gioscito.core.flow.data;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.content.UnknownFieldVerifier;

public abstract class PsQueryUnknownFieldVerifier {

	public static void verify(PsQuery psQuery, UnknownFieldVerifier verifier) {
		Set<String> keys = extractKeys(psQuery);
		
		verifier.verify(keys, true);
	}
	
	public static void verify(PsCriteria psCriteria, UnknownFieldVerifier verifier) {
		Set<String> keys = extractKeys(psCriteria);
		
		verifier.verify(keys, true);
	}
	
	private static Set<String> extractKeys(PsQuery psQuery) {
		Set<String> keys = new HashSet<String>();
		
		if(psQuery.isEmpty()) {
			return keys;
		}
		
		keys.addAll(extractKeys(psQuery.getCriteria()));
		
		PsSort sort = psQuery.getSort();
		
		if(sort != null) {
			keys.addAll(sort.getProperties());
		}
		
		return keys;
	}
	
	private static Set<String> extractKeys(PsCriteria psCriteria) {
		Set<String> keys = new HashSet<>();
		
		keys.add(psCriteria.getKey());
		
		List<PsCriteria> criterias = new ArrayList<>();
		criterias.addAll(psCriteria.getAndCriteriaChain());
		criterias.addAll(psCriteria.getOrCriteriaChain());
		
		criterias.stream()
		.flatMap(psc -> extractKeys(psc).stream())
		.forEach(keys::add);
		
		return keys;
	}
	
}
