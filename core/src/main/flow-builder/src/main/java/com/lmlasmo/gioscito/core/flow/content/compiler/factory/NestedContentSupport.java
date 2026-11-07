package com.lmlasmo.gioscito.core.flow.content.compiler.factory;

import java.util.Set;

public interface NestedContentSupport {
	
	public default boolean containsOption(NestedContentOption option) {
		return nestedOptions().contains(option);
	}
	
	public default Set<NestedContentOption> nestedOptions() {
		return Set.of(NestedContentOption.ON_NESTED);
	}
	
	public static enum NestedContentOption {
		ON_NESTED,
		ON_ARRAY,
		ON_STRUCT
	}
	
}
