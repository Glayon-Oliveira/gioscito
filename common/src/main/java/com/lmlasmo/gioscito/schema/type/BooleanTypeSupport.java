package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.schema.type.support.BooleanContentParserFactory;
import com.lmlasmo.gioscito.schema.type.support.BooleanTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BooleanTypeSupport {
	
	public static BooleanTypeParser typeParser() {
		return new BooleanTypeParser();
	}
	
	public static BooleanContentParserFactory contentParserFactory() {
		return new BooleanContentParserFactory();
	}
	
}