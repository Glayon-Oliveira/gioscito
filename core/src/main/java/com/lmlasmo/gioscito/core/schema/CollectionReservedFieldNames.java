package com.lmlasmo.gioscito.core.schema;

import java.util.HashSet;
import java.util.Set;

import lombok.NonNull;

public final class CollectionReservedFieldNames extends HashSet<SystemField> {

	private static final long serialVersionUID = 1L;
	
	public CollectionReservedFieldNames() {
		super(Set.of(
				new IDField()
				));
	}
	
	public CollectionReservedFieldNames(@NonNull Set<SystemField> fields) {
		super(fields);
		add(new IDField());
	}

}
