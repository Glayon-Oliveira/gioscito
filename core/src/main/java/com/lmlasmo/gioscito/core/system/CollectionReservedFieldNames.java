package com.lmlasmo.gioscito.core.system;

import java.util.HashSet;
import java.util.Set;

public final class CollectionReservedFieldNames extends HashSet<SystemField> {

	private static final long serialVersionUID = 1L;
	
	public CollectionReservedFieldNames() {
		super(Set.of(
				new IDField()
				));
	}

}
