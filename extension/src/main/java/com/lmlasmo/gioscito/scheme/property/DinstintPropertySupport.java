package com.lmlasmo.gioscito.scheme.property;

import com.lmlasmo.gioscito.scheme.property.support.DistinctContentTransformerFactory;
import com.lmlasmo.gioscito.scheme.property.support.DistinctPropertyParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DinstintPropertySupport {

	public static DistinctPropertyParser propertyParser() {
		return new DistinctPropertyParser();
	}
	
	public static DistinctContentTransformerFactory contentTransformerFactory() {
		return new DistinctContentTransformerFactory();
	}
	
}
