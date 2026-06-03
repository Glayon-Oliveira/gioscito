package com.lmlasmo.gioscito.core.content.compiler.factory;

import java.util.Set;

public interface ContentInnerSupport {
	
	public default boolean containsOption(ContentInnerOption option) {
		return innerOptions().contains(option);
	}
	
	public default Set<ContentInnerOption> innerOptions() {
		return Set.of(ContentInnerOption.ON_INNER);
	}
	
	public static enum ContentInnerOption {
		ON_INNER,
		ON_ARRAY,
		ON_STRUCT
	}
	
}
