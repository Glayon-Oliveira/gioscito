package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.schema.type.support.StringContentParserFactory;
import com.lmlasmo.gioscito.schema.type.support.StringTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StringTypeSupport {
	
	public static StringTypeParser typeParser() {
		return new StringTypeParser();
	}
	
	public static StringContentParserFactory contentParserFactory() {
		return new StringContentParserFactory();
	}
	
}