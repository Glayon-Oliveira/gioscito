package com.lmlasmo.gioscito.schema.property;

import com.lmlasmo.gioscito.schema.property.support.DistinctContentTransformerFactory;
import com.lmlasmo.gioscito.schema.property.support.DistinctPropertyParser;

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
